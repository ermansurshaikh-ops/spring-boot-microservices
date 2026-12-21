
package com.ecommerce.orderservice.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "PRODUCT-SERVICE")
public interface ProductFeignClient {

    @GetMapping("/api/v1/products/{id}")
    Map getProductById(
            @PathVariable("id") Long productId,
            @RequestHeader("X-Correlation-ID") String correlationId
    );
}
