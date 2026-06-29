# FirstClub — Membership Program with Tiers

A backend system for subscription‑based memberships with **configurable, tiered benefits**, integrated into the shopping/checkout journey. Built in Java + Spring Boot with a strong emphasis on low‑level design: clean abstractions, classic design patterns, modularity, and thread‑safety.

> The whole business core is **framework‑agnostic** (no Spring imports). Spring lives only at the edges (controllers + wiring). That boundary means the domain can be run and verified with nothing but a JDK — see [Zero‑dependency demo](#zero-dependency-demo).

---

## Table of contents

- [What it does](#what-it-does)
- [Architecture](#architecture)
- [Design patterns](#design-patterns)
- [Domain model](#domain-model)
- [Default catalogue (tiers, perks, criteria)](#default-catalogue)
- [Concurrency](#concurrency)
- [Run it](#run-it)
- [API reference](#api-reference)
- [Guided demo (curl)](#guided-demo-curl)
- [Testing](#testing)
- [Project structure](#project-structure)
- [Design decisions & assumptions](#design-decisions--assumptions)

---

## What it does

Requirement coverage:

| # | Requirement | Where |
|---|-------------|-------|
| 1 | **Membership plans** — Monthly / Quarterly / Yearly, each priced | `BillingCycle`, `MembershipPlan`, `StandardPricingStrategy` (commitment discounts for longer cycles) |
| 2 | **Benefits (optional)** — free delivery, extra % discount, exclusive deals, early access, priority support; **per‑tier & configurable** | `Benefit` strategy hierarchy + `BenefitEngine`; tiers hold a configurable list of benefits |
| 3 | **User actions** — get plans/tiers, subscribe (plan + tier), upgrade / downgrade / cancel, track current membership & expiry | `CatalogController`, `SubscriptionController`, `SubscriptionService` |
| 4 | **Tiers (Silver/Gold/Platinum)** — move through tiers by orders > X, monthly spend, or cohort | Specification pattern (`TierEligibilitySpecification`), `TierEvaluationService`, auto‑promotion via `sync-tier` |
| ★ | **Checkout integration** | `CheckoutService` applies the member's tier perks to a cart |
| ★ | **Concurrency** | per‑user striped locks + optimistic locking (see [Concurrency](#concurrency)) |
| ★ | **Auditing / notifications / analytics** | Observer pattern (`DomainEventPublisher` + listeners) |

---

## Architecture

A **hexagonal (ports & adapters)** layout. The domain and services know nothing about HTTP or Spring; they depend only on repository *interfaces*. Adapters (in‑memory repositories, REST controllers) plug into those ports.

```mermaid
flowchart TB
    subgraph Adapters["Inbound adapters (Spring)"]
        C[REST Controllers]
        EH[GlobalExceptionHandler]
        SW[Swagger UI]
    end
    subgraph App["Application services (plain Java)"]
        SS[SubscriptionService]
        TE[TierEvaluationService]
        CO[CheckoutService]
        PR[PricingService]
        CA[MembershipCatalogService]
        OR[OrderService]
    end
    subgraph Domain["Domain (plain Java)"]
        M[Entities & Value Objects]
        BEN[Benefit strategies + BenefitEngine]
        SPEC[Tier specifications]
        STATE[Subscription state machine]
        EV[Domain events]
    end
    subgraph Ports["Ports"]
        RP[Repository interfaces]
    end
    subgraph Out["Outbound adapters"]
        IM[In‑memory repositories]
        L[Event listeners: audit / notify / analytics]
    end

    C --> SS & TE & CO & PR & CA & OR
    SS & TE & CO & OR --> RP
    SS --> EV
    SS --> BEN
    TE --> SPEC
    SS --> STATE
    RP -.implemented by.-> IM
    EV -.delivered to.-> L
```

**Wiring.** The services are *not* annotated with `@Service`. Instead a single plain‑Java composition root, [`MembershipModule`](src/main/java/com/firstclub/membership/bootstrap/MembershipModule.java), constructs the whole object graph, and Spring's [`BeanConfig`](src/main/java/com/firstclub/membership/config/BeanConfig.java) simply exposes those objects as beans. One definition of wiring, usable with or without Spring.

---

## Design patterns

| Pattern | Used for | Key types |
|--------|----------|-----------|
| **Strategy** | each membership perk is a self‑applying strategy; pricing is a strategy | `Benefit` (+ `FreeDeliveryBenefit`, `PercentageDiscountBenefit`, …), `PricingStrategy` |
| **Specification** | composable, configurable tier‑qualification criteria with `and`/`or`/`not` | `TierEligibilitySpecification`, `MinOrderCountSpecification`, `CohortMembershipSpecification`, … |
| **State** | subscription lifecycle with valid transitions enforced in one place | `SubscriptionState` (+ `Pending`/`Active`/`Cancelled`/`Expired`) |
| **Observer** | decoupled side effects (audit, notifications, analytics) | `DomainEventPublisher`, `DomainEventListener`, `AuditTrailListener`, … |
| **Repository** | storage abstraction; in‑memory now, swappable later | `*Repository` interfaces + `inmemory.*` |
| **Builder** | safe construction of rich entities | `User`, `Order`, `Subscription`, `MembershipTier`, `UserActivitySnapshot` |
| **Factory** | readable construction of configured perks / specs | `Benefits`, `TierSpecifications` |
| **Value Object** | immutable, self‑validating domain values | `Money`, `Percentage`, `DateRange` |
| **Composition Root / DI** | single framework‑agnostic wiring | `MembershipModule` |

The **Open/Closed Principle** is the throughline: a new perk = one new `Benefit` class; a new qualification rule = one new `Specification`; a new reaction to events = one new listener — all with **zero edits** to existing code.

---

## Domain model

```mermaid
classDiagram
    class User { id; name; email; Set~Cohort~ cohorts }
    class MembershipPlan { id; BillingCycle; name }
    class MembershipTier { TierLevel; Money monthlyPrice; List~Benefit~ benefits; TierEligibilitySpecification eligibility }
    class Subscription { id; userId; planId; TierLevel tier; SubscriptionStatus status; DateRange period; version }
    class Order { id; userId; Money amount; OrderStatus status; placedAt }
    class Benefit { <<interface>> type(); apply() }
    class TierEligibilitySpecification { <<interface>> isSatisfiedBy(); and(); or(); not() }
    class SubscriptionState { <<interface>> activate(); cancel(); renew(); changeTier() }

    MembershipTier "1" o-- "*" Benefit
    MembershipTier "1" --> "1" TierEligibilitySpecification
    Subscription "1" --> "1" SubscriptionState
    Subscription --> MembershipPlan
    Subscription --> MembershipTier
    User "1" --> "*" Subscription
    User "1" --> "*" Order
```

**Subscription lifecycle (State pattern):**

```mermaid
stateDiagram-v2
    [*] --> PENDING_ACTIVATION
    PENDING_ACTIVATION --> ACTIVE: activate
    PENDING_ACTIVATION --> CANCELLED: cancel
    ACTIVE --> ACTIVE: upgrade / downgrade / renew
    ACTIVE --> CANCELLED: cancel
    ACTIVE --> EXPIRED: period elapsed
    EXPIRED --> ACTIVE: renew
    EXPIRED --> CANCELLED: cancel
    CANCELLED --> [*]
```

---

## Default catalogue

Configured in one place — [`MembershipModule.seedCatalog()`](src/main/java/com/firstclub/membership/bootstrap/MembershipModule.java). Prices are per‑month (₹, INR); the billing cycle multiplies them and applies a commitment discount (Quarterly −5%, Yearly −15%).

| Tier | Monthly | Perks | Auto‑qualification criteria |
|------|--------:|-------|------------------------------|
| **Silver** | 99 | Free delivery over ₹499; extra 5% off | open to all |
| **Gold** | 199 | Free delivery (always); extra 10% off; exclusive coupons | ≥ 5 orders **and** ≥ ₹5,000 spent (30‑day window) **or** CORPORATE cohort |
| **Platinum** | 399 | Free delivery; extra 15% off; exclusive coupons; 24h early access; priority support | ≥ 10 orders **and** ≥ ₹20,000 spent **or** VIP_PARTNER cohort |

---

## Concurrency

State‑changing subscription operations are made safe two ways:

1. **Per‑user striped locks** ([`LockRegistry`](src/main/java/com/firstclub/membership/service/concurrency/LockRegistry.java)) — every `subscribe/upgrade/downgrade/cancel/renew` for a given user runs under a lock keyed by user id. Two concurrent subscribes for the same user can therefore never both create an "only" active membership. Striping (a fixed array of locks) gives per‑user serialisation with bounded memory and full parallelism across *different* users.
2. **Optimistic locking** ([`InMemorySubscriptionRepository`](src/main/java/com/firstclub/membership/repository/inmemory/InMemorySubscriptionRepository.java)) — each `Subscription` carries a `version`; `save` uses the atomic `ConcurrentMap.compute` to compare‑and‑set, rejecting stale writes (`OptimisticLockException`) instead of silently losing updates.

Supporting pieces: all repositories use `ConcurrentHashMap`; ids come from an atomic [`SequentialIdGenerator`](src/main/java/com/firstclub/membership/common/SequentialIdGenerator.java); the event publisher uses `CopyOnWriteArrayList`; analytics counters use `LongAdder`. Both guarantees are exercised by `ConcurrencyTest` and the `SelfCheck` demo.

---

## Run it

### Option A — full REST API (Spring Boot)

```bash
./gradlew bootRun
```

Then open **http://localhost:8080/swagger-ui.html**. Demo data (users `alice`, `bob-corp`, `carol-vip`, `dave`) is seeded at startup.

> If `./gradlew` reports a missing `gradle-wrapper.jar` (it is not committed), run `gradle wrapper` once with any local Gradle ≥ 7, or just open the project in IntelliJ IDEA, which bootstraps Gradle automatically. Then `./gradlew bootRun`.

### Zero‑dependency demo

No Gradle, no internet, no Spring — only a JDK. Compiles the framework‑agnostic core and runs an end‑to‑end, asserted walkthrough of every flow (subscribe → upgrade → checkout → auto‑qualify → renew → expire → cancel, plus concurrency checks):

```bash
./run-demo.sh
```

This is the same business logic the REST API exposes, exercised headlessly.

---

## API reference

Base path `/api/v1`. Full, interactive docs at `/swagger-ui.html`.

| Method | Path | Purpose |
|-------|------|---------|
| GET | `/plans` | List plans (billing cycles) |
| GET | `/tiers` | List tiers with perks + criteria |
| GET | `/tiers/{level}` | One tier |
| GET | `/pricing?tier=GOLD&billingCycle=YEARLY` | Price a tier for a cycle |
| POST | `/users` | Register a user |
| GET | `/users/{id}` | Get a user |
| POST | `/subscriptions` | Subscribe (plan + tier) |
| GET | `/users/{id}/membership` | Current membership + expiry |
| GET | `/users/{id}/memberships` | Membership history |
| POST | `/users/{id}/membership/upgrade` | Upgrade tier |
| POST | `/users/{id}/membership/downgrade` | Downgrade tier |
| POST | `/users/{id}/membership/renew` | Renew / extend |
| POST | `/users/{id}/membership/cancel` | Cancel |
| POST | `/users/{id}/membership/sync-tier` | Auto‑promote by activity |
| POST | `/users/{id}/orders` | Record an order |
| GET | `/users/{id}/tier-eligibility` | Which tier the user qualifies for, and why |
| POST | `/users/{id}/checkout/quote` | Price a cart with member perks |
| GET | `/users/{id}/membership-events` | Audit trail of membership events |

---

## Guided demo (curl)

```bash
# 1. Browse the catalogue
curl localhost:8080/api/v1/plans
curl localhost:8080/api/v1/tiers

# 2. Alice was seeded with a Silver monthly membership
curl localhost:8080/api/v1/users/alice/membership

# 3. Upgrade Alice to Gold
curl -X POST localhost:8080/api/v1/users/alice/membership/upgrade \
     -H 'Content-Type: application/json' -d '{"tier":"GOLD"}'

# 4. Checkout a cart as Alice — Gold gives free delivery + 10% off
curl -X POST localhost:8080/api/v1/users/alice/checkout/quote \
     -H 'Content-Type: application/json' \
     -d '{"lines":[{"sku":"TV-55","category":"electronics","unitPrice":600,"quantity":1}],"baseDeliveryFee":50}'

# 5. Dave placed 6 recent orders → he now qualifies for Gold
curl localhost:8080/api/v1/users/dave/tier-eligibility

# 6. Subscribe Dave, then auto‑promote him by activity
curl -X POST localhost:8080/api/v1/subscriptions \
     -H 'Content-Type: application/json' \
     -d '{"userId":"dave","billingCycle":"YEARLY","tier":"SILVER"}'
curl -X POST localhost:8080/api/v1/users/dave/membership/sync-tier

# 7. Inspect the audit trail
curl localhost:8080/api/v1/users/alice/membership-events
```

---

## Testing

```bash
./gradlew test
```

- **Unit** — `Money`, `Percentage`, pricing math, tier specifications, the subscription state machine, the benefit engine.
- **Service / integration** — subscribe, duplicate guard, upgrade/downgrade direction guards, renew, cancel, time‑based expiry (via an injectable `MutableClock`), activity‑ and cohort‑based qualification.
- **Concurrency** — 32 threads racing to subscribe the same user → exactly one wins; optimistic‑lock rejects a stale write.
- **End‑to‑end** — `@SpringBootTest` driving the real HTTP API.

---

## Project structure

```
src/main/java/com/firstclub/membership
├── common/            IdGenerator, MutableClock, exceptions
├── domain/
│   ├── enums/         BillingCycle, TierLevel, BenefitType, SubscriptionStatus, Cohort, …
│   ├── vo/            Money, Percentage, DateRange   (immutable value objects)
│   ├── model/         User, Order, MembershipPlan, MembershipTier, Cart, CartLine
│   ├── benefit/       Benefit strategy hierarchy + BenefitEngine + Checkout VOs
│   ├── tier/          Specification pattern for tier qualification
│   ├── pricing/       PricingStrategy + StandardPricingStrategy
│   ├── subscription/  Subscription aggregate + State pattern
│   └── event/         Domain events, publisher, listeners (Observer)
├── repository/        Repository ports + inmemory adapters
├── service/           Application services (+ concurrency/LockRegistry)
├── bootstrap/         MembershipModule (composition root), DataSeeder
├── config/            Spring wiring, OpenAPI, properties
├── api/               Controllers, DTOs, GlobalExceptionHandler
└── demo/              SelfCheck (headless, dependency‑free verification)
```

---

## Design decisions & assumptions

- **Plans vs tiers.** A *plan* is the billing cycle (Monthly/Quarterly/Yearly); a *tier* (Silver/Gold/Platinum) carries perks and price. You subscribe to a *plan + tier*; the payable amount is `tier.monthlyPrice × cycle.months − commitment discount`.
- **Manual + automatic tiers.** Members may explicitly upgrade/downgrade, **and** the system can auto‑promote them when their activity meets a tier's criteria (`/sync-tier`). Auto‑qualification only ever promotes, never demotes.
- **Tier changes apply immediately**; the new rate is charged at the next renewal (no mid‑cycle proration, kept intentionally simple).
- **Expiry** is evaluated lazily on read/mutation against an injectable `Clock`, which keeps time deterministic in tests and avoids a background scheduler for this exercise.
- **In‑memory persistence** sits behind repository interfaces, so swapping in JPA/Mongo is a pure adapter change.
- **Money** is always an amount + currency with banker's rounding; operations across currencies fail fast.
```
