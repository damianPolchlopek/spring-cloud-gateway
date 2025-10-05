package com.example.Spring.Cloud.Gateway;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryUserServiceTest {

    @Test
    void shouldValidateCorrectCredentials() {
        InMemoryUserService service = new InMemoryUserService();
        assertTrue(service.validateUser("admin", "password"));
    }

    @Test
    void shouldRejectWrongPassword() {
        InMemoryUserService service = new InMemoryUserService();
        assertFalse(service.validateUser("admin", "wrong"));
    }

    @Test
    void shouldRejectUnknownUser() {
        InMemoryUserService service = new InMemoryUserService();
        assertFalse(service.validateUser("unknown", "password"));
    }
}