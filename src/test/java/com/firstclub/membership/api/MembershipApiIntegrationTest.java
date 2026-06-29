package com.firstclub.membership.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end test of the running Spring Boot application: real HTTP requests against the
 * controllers, the global exception handler, JSON (de)serialisation and the wired services.
 * Exercises the demo data seeded at startup.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MembershipApiIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void listsThreeTiersWithPerks() {
        ResponseEntity<String> resp = rest.getForEntity("/api/v1/tiers", String.class);
        assertEquals(200, resp.getStatusCode().value());
        String body = resp.getBody();
        assertTrue(body.contains("SILVER") && body.contains("GOLD") && body.contains("PLATINUM"));
        assertTrue(body.contains("Free delivery"));
    }

    @Test
    void seededMemberHasSilverMembership() {
        ResponseEntity<String> resp = rest.getForEntity("/api/v1/users/alice/membership", String.class);
        assertEquals(200, resp.getStatusCode().value());
        assertTrue(resp.getBody().contains("SILVER"));
    }

    @Test
    void duplicateSubscribeReturnsConflict() {
        Map<String, Object> body = new HashMap<>();
        body.put("userId", "alice");
        body.put("billingCycle", "MONTHLY");
        body.put("tier", "GOLD");
        ResponseEntity<String> resp = post("/api/v1/subscriptions", body);
        assertEquals(409, resp.getStatusCode().value());
        assertTrue(resp.getBody().contains("DUPLICATE_SUBSCRIPTION"));
    }

    @Test
    void unknownMemberReturnsNotFound() {
        ResponseEntity<String> resp = rest.getForEntity("/api/v1/users/nobody/membership", String.class);
        assertEquals(404, resp.getStatusCode().value());
    }

    @Test
    void daveQualifiesForGoldByActivity() {
        ResponseEntity<String> resp = rest.getForEntity("/api/v1/users/dave/tier-eligibility", String.class);
        assertEquals(200, resp.getStatusCode().value());
        assertTrue(resp.getBody().contains("\"eligibleTier\":\"GOLD\""));
    }

    @Test
    void checkoutAppliesMemberPerks() {
        Map<String, Object> line = new HashMap<>();
        line.put("sku", "TV-55");
        line.put("category", "electronics");
        line.put("unitPrice", 600);
        line.put("quantity", 1);
        Map<String, Object> body = new HashMap<>();
        body.put("lines", List.of(line));
        body.put("baseDeliveryFee", 50);

        ResponseEntity<String> resp = post("/api/v1/users/alice/checkout/quote", body);
        assertEquals(200, resp.getStatusCode().value());
        assertTrue(resp.getBody().contains("\"freeDelivery\":true"));
    }

    private ResponseEntity<String> post(String url, Map<String, Object> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return rest.exchange(url, HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
    }
}
