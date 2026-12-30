
package com.ecommerce.orderservice.client;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import jakarta.annotation.PostConstruct;

@Component
public class ProductClient {

    private final ProductFeignClient productFeignClient;

    private final CircuitBreakerFactory circuitBreakerFactory;

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    private static final Logger log =
            LoggerFactory.getLogger(ProductClient.class);

    public ProductClient(
            ProductFeignClient productFeignClient,
            CircuitBreakerFactory circuitBreakerFactory,
            CircuitBreakerRegistry circuitBreakerRegistry) {

        this.productFeignClient = productFeignClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    public Map getProduct(Long productId, String correlationId) {
//    	return circuitBreakerFactory
//
//                .create("productService")
//
//                .run(
//
//                    () -> webClient.get()
//
//                            .uri("/api/products/{id}", productId)
//
//                            .header("X-Correlation-ID", correlationId)
//
//                            .retrieve()
//
//                            .bodyToMono(Map.class)
//
//                            .block(),
//
//                    exception -> productFallback(productId, exception)
//
//                );

        return circuitBreakerFactory
                .create("productService")
                .run(
                    () -> productFeignClient.getProductById(
                            productId, correlationId),
                    exception -> productFallback(productId, exception)
                );
    }

    public Map<String, Object> productFallback(
            Long productId, Throwable exception) {

        log.error("Product Service call failed: {}",
                exception.getMessage());

        if (exception instanceof feign.FeignException.NotFound) {
            throw (feign.FeignException.NotFound) exception;
        }

        return Map.of(
                "id", productId,
                "name", "Product temporarily unavailable",
                "price", 0
        );
    }

    @PostConstruct
    public void registerCircuitBreakerEvents() {

        var circuitBreaker =
                circuitBreakerRegistry.circuitBreaker("productService");

        circuitBreaker.getEventPublisher()
                .onStateTransition(event ->
                        log.info("Circuit Breaker State Changed: {}",
                                event.getStateTransition()));
    }
}
