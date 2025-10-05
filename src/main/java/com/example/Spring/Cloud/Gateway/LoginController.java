package com.example.Spring.Cloud.Gateway;

import com.example.Spring.Cloud.Gateway.services.DremioService;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@RestController
public class LoginController {

    private final InMemoryUserService userService;
    private final DremioService dremioService;


    @PostMapping("/apiv2/login")
    public Mono<ResponseEntity<Object>> loginPost(@RequestBody ObjectNode authenticationPayload) {
        System.out.println("[POST] Login");
        String userName = authenticationPayload.get("userName").asText();
        String userPassword = authenticationPayload.get("password").asText();

        Mono<ObjectNode> authenticate = dremioService.authenticate(userName, userPassword);

        System.out.println("Autenticate: " + authenticate);
        System.out.println(userName);
        System.out.println(userPassword);

        return authenticate.flatMap(jsonNodes -> Mono.just(ResponseEntity.ok().body(authenticate)));
    }

    @GetMapping("/apiv2/login")
    public Mono<ResponseEntity<Object>> loginGet(@RequestHeader HttpHeaders httpHeaders) {
        System.out.println("[GET] Login");
        String authorization = extractToken(httpHeaders);
        System.out.println("Authorization: " + authorization);

        return dremioService.loginStatus(authorization)
                .map(voidResponseEntity -> ResponseEntity.ok().build())
                .onErrorReturn(ResponseEntity.status(401).build());
    }

    @DeleteMapping("/apiv2/login")
    public Mono<ResponseEntity<Object>> logout(@RequestHeader HttpHeaders httpHeaders) {
        System.out.println("[DELETE] Login");

        return Mono.empty();
    }

    public static String extractToken(HttpHeaders httpHeaders) {
        return httpHeaders.getFirst("Authorization");
    }
}

