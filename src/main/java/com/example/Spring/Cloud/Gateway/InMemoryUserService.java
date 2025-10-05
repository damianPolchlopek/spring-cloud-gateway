package com.example.Spring.Cloud.Gateway;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class InMemoryUserService {

    private final Map<String, String> users = Map.of(
            "admin", "password",
            "user", "1234"
    );

    public boolean validateUser(String username, String password) {
        return users.containsKey(username) && users.get(username).equals(password);
    }
}
