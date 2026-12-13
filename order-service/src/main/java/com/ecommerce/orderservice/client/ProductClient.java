
package com.ecommerce.orderservice.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import jakarta.annotation.PostConstruct;

import java.util.Map;

@Component
public class ProductClient {

    private final WebClient webClient;
    private final CircuitBreakerFactory circuitBreakerFactory;
    private final CircuitBreakerRegistry circuitBreakerRegistry;
    
    private static final Logger log =
            LoggerFactory.getLogger(ProductClient.class);

    public ProductClient(
            CircuitBreakerFactory circuitBreakerFactory,
            CircuitBreakerRegistry circuitBreakerRegistry,
            WebClient.Builder webClientBuilder) {

        this.circuitBreakerFactory = circuitBreakerFactory;
        this.circuitBreakerRegistry = circuitBreakerRegistry;

        this.webClient = webClientBuilder
                .baseUrl("http://product-service")
                .build();
    }
    public Map getProduct(Long productId, String correlationId) {

        return circuitBreakerFactory
                .create("productService")
                .run(
                    () -> webClient.get()
                            .uri("/api/products/{id}", productId)
                            .header("X-Correlation-ID", correlationId)
                            .retrieve()
                            .bodyToMono(Map.class)
                            .block(),

                    exception -> productFallback(productId, exception)
                );
    }

    public Map productFallback(Long productId, Throwable exception) {

        return Map.of(
                "id", productId,
                "name", "Product temporarily unavailable",
                "price", 0
        );
    }
    
    @PostConstruct
    public void registerCircuitBreakerEvents() {

        io.github.resilience4j.circuitbreaker.CircuitBreaker circuitBreaker =
                circuitBreakerRegistry.circuitBreaker("productService");

        circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                        log.info("Circuit Breaker State Changed: {}",
                                event.getStateTransition()));
    }
}
