package com.example.Spring.Cloud.Gateway.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.ArrayList;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class DremioService {

    private final URI baseURI = URI.create("http://localhost:9047");
    private final String user = "user";
    private final String password = "M@yszka789";

    private final WebClient webClient;

    public Mono<ObjectNode> authenticate(String username, String password) {

        ObjectNode payload = JsonNodeFactory.instance.objectNode();
        payload.set("userName", new TextNode(username));
        payload.set("password", new TextNode(password));

        return webClient.post()
                .uri(baseURI.resolve("/apiv2/login"))
                .bodyValue(payload)
                .exchangeToMono(clientResponse -> {
                    HttpStatusCode statusCode = clientResponse.statusCode();

                    if (!HttpStatus.OK.equals(statusCode)){
                        log.error("Dremio respond with status code: {} ", clientResponse.statusCode());
                        return Mono.error(new RuntimeException("Authentication error"));
                    } else {
                        log.info("Sucessfully autenticated: {}", username);
                        return clientResponse.bodyToMono(ObjectNode.class);
                    }
                });

    }

    public Mono<JsonNode> setUpUser(String userName, String password) {
        return findUserByUserName(userName);
    }

    private Mono<JsonNode> findUserByUserName(String userName) {
        return requestToken()
                .flatMap(token ->
                        webClient.get()
                                .uri(baseURI.resolve("/apiv2/users/search?filter=" + userName))
                                .headers(addTokenToHeader(token))
                                .exchange()
                                .flatMap(clientResponse -> {
                                    if (HttpStatus.OK.equals(clientResponse.statusCode())) {
                                        return clientResponse.bodyToMono(JsonNode.class);
                                    } else {
                                        return Mono.error(new RuntimeException(""));
                                    }
                                })
                                .flatMap(jsonNode -> {
                                    JsonNode users = jsonNode.withArray("users");
                                    if (users.isEmpty()) {
                                        return Mono.empty();
                                    } else {
                                        return Mono.just(users.get(0));
                                    }
                                })
                );
    }

    private Mono<String> requestToken() {
        return authenticate(user, password)
                .map(jsonNodes -> jsonNodes.get("token").asText());
    }

    public Mono<ResponseEntity<byte[]>> loginStatus(String token) {
        if (token == null) {
            return Mono.error(new IllegalArgumentException("token is required"));
        }

        return webClient
                .get()
                .uri(baseURI.resolve("/apiv2/login?nocache=true"))
                .headers(addTokenToHeader(token))
                .exchange()
                .flatMap(clientResponse -> Mono.empty());
    }

    private Consumer<HttpHeaders> addTokenToHeader(String token) {
        String authorization = token.startsWith("_dremio") ? token : "_dremio" + token;
        return httpHeaders -> httpHeaders.set("Authorization", authorization);
    }
}
