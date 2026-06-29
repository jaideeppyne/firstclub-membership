# Design notes (Low‑Level Design)

This document complements the [README](../README.md) with the *why* behind the structure, a few
sequence diagrams, and a guide to extending the system.

## Guiding principles

- **Model the domain, not the framework.** Entities, value objects and services are plain Java.
  Spring is an adapter at the edge, introduced through a single composition root
  (`MembershipModule`). This keeps the core testable in isolation and portable.
- **Make illegal states unrepresentable.** Value objects (`Money`, `Percentage`, `DateRange`)
  validate on construction; the subscription State machine forbids invalid transitions; builders
  enforce required fields. Bugs become compile/throw‑time, not silent corruption.
- **Open for extension, closed for modification.** The three axes most likely to change — perks,
  tier criteria, and reactions to events — are each a one‑class extension point.

## Key flows

### Subscribe

```mermaid
sequenceDiagram
    actor U as Client
    participant SC as SubscriptionController
    participant SS as SubscriptionService
    participant LK as LockRegistry (per-user)
    participant PR as PricingService
    participant RE as SubscriptionRepository
    participant EV as DomainEventPublisher

    U->>SC: POST /subscriptions {userId, cycle, tier}
    SC->>SS: subscribe(...)
    SS->>LK: executeExclusively(userId)
    LK->>SS: (lock held)
    SS->>RE: findActiveByUserId(userId)
    alt already active
        SS-->>SC: DuplicateSubscriptionException (409)
    else none
        SS->>PR: quote(tier, cycle)
        SS->>SS: build + activate (State: PENDING→ACTIVE)
        SS->>RE: save (optimistic version=0→1)
        SS->>EV: publish(SubscriptionCreatedEvent)
        SS-->>SC: SubscriptionResponse (201)
    end
```

### Auto‑qualification by activity

```mermaid
sequenceDiagram
    actor U as Client
    participant SS as SubscriptionService
    participant TE as TierEvaluationService
    participant OR as OrderRepository
    participant TR as MembershipTierRepository

    U->>SS: POST /membership/sync-tier
    SS->>TE: evaluate(userId)
    TE->>OR: findActivityByUserSince(userId, now-30d)
    TE->>TE: build UserActivitySnapshot(orders, spend, cohorts)
    TE->>TR: for each tier: spec.isSatisfiedBy(snapshot)
    TE-->>SS: highest qualifying TierLevel
    alt eligible > current
        SS->>SS: changeTier(AUTO_QUALIFICATION)
        SS->>SS: save + publish TierChangedEvent
    end
```

### Checkout

```mermaid
sequenceDiagram
    actor U as Client
    participant CC as CheckoutController
    participant CS as CheckoutService
    participant SR as SubscriptionRepository
    participant BE as BenefitEngine

    U->>CC: POST /checkout/quote {cart}
    CC->>CS: priceCheckout(userId, cart)
    CS->>SR: findActiveByUserId(userId)
    alt active member
        CS->>BE: priceCheckout(context, tier.benefits)
        BE->>BE: fold each Benefit over the quote builder
        BE-->>CS: CheckoutQuote (discount, free delivery, perks)
    else non-member
        CS-->>CC: list price + standard delivery
    end
```

## Extending the system

| You want to… | Do this | Touches existing code? |
|--------------|---------|------------------------|
| Add a new perk (e.g. cashback) | Add a `BenefitType` value + a `Benefit` implementation; attach it to a tier in the catalog | No (Open/Closed) |
| Add a new qualification rule (e.g. "active for N months") | Add a `TierEligibilitySpecification` implementation; compose it via `and/or` | No |
| Add a new tier | Add a `TierLevel` value + a `MembershipTier.builder(...)` entry in `seedCatalog()` | Only the catalog |
| React to events (e.g. push to Kafka) | Add a `DomainEventListener` and register it | No |
| Change pricing (promos, regional) | Add a `PricingStrategy` implementation; bind it in wiring | No |
| Use a real database | Implement the `*Repository` interfaces with JPA; rebind in `MembershipModule`/`BeanConfig` | No service/domain change |

## SOLID mapping

- **S**RP — each service owns one workflow; mapping lives in DTOs; wiring lives in the module.
- **O**CP — perks, specs, listeners, pricing are all extension points (above).
- **L**SP — every `Benefit`/`Specification`/`SubscriptionState` is fully substitutable behind its interface.
- **I**SP — narrow, purpose‑built ports (`OrderRepository` exposes only what callers need).
- **D**IP — services depend on repository *interfaces*; concrete adapters are injected.

## Notable trade‑offs

- **In‑memory storage** keeps the exercise self‑contained; the Repository abstraction makes a
  real datastore a drop‑in.
- **Lazy expiry** (checked on access) avoids a scheduler; a production system would add a
  background sweeper publishing `SubscriptionExpiredEvent` proactively (the event already exists).
- **Tier changes are immediate, billed next cycle** — no proration, to keep pricing legible.
- **Synchronous event dispatch** is simplest and ordering‑friendly; the publisher interface allows
  an async implementation later without touching publishers.
