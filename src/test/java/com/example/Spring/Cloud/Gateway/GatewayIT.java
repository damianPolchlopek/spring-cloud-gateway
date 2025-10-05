package com.example.Spring.Cloud.Gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayIT{

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void shouldRedirectToHomeWhenCredentialsValid() {
        webTestClient.post()
                .uri("/auth/login?username=admin&password=password")
                .exchange()
                .expectStatus().isFound()
                .expectHeader().valueEquals("Location", "http://localhost:8080/home");
    }

    @Test
    void shouldReturn401WhenCredentialsInvalid() {
        webTestClient.post()
                .uri("/auth/login?username=admin&password=wrong")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
