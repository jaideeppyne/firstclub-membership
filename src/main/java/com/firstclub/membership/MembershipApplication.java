package com.firstclub.membership;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot entry point for the FirstClub Membership service.
 *
 * <p>Run with {@code ./gradlew bootRun} and open {@code http://localhost:8080/swagger-ui.html}.</p>
 */
@SpringBootApplication
public class MembershipApplication {

    public static void main(String[] args) {
        SpringApplication.run(MembershipApplication.class, args);
    }
}
