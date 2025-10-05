package com.example.Spring.Cloud.Gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.Mockito.when;

@WebFluxTest(LoginController.class)
@Import(SecurityConfig.class)
class LoginControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private InMemoryUserService userService;

    @Test
    void shouldRedirectOnValidCredentials() {
        when(userService.validateUser("admin", "password")).thenReturn(true);

        webTestClient.post()
                .uri("/auth/login?username=admin&password=password")
                .exchange()
                .expectStatus().isFound() // 302
                .expectHeader().valueEquals("Location", "http://localhost:8080/home");
    }

    @Test
    void shouldReturnUnauthorizedOnInvalidCredentials() {
        when(userService.validateUser("admin", "wrong")).thenReturn(false);

        webTestClient.post()
                .uri("/auth/login?username=admin&password=wrong")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
