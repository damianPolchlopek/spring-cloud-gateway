package com.example.Spring.Cloud.Gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Configuration
public class WebConfig {

    @Bean
    public WebClient webClient() {
        return WebClient.builder().filters(filters -> {
            filters.add(ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
                log.info("Client request: {} {}", clientRequest.method(), clientRequest.url());
                log.info("    headers: {}", clientRequest.headers());
                log.info("    attributes: {}", clientRequest.attributes());
                return Mono.just(clientRequest);
            }));
            filters.add(ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
                log.info("Client response: {}", clientResponse.statusCode());
                log.info("     headers: {}", clientResponse.headers().asHttpHeaders());
                return Mono.just(clientResponse);
            }));
        }).build();
    }

}
