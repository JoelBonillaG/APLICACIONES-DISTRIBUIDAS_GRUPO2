package com.event_driver_architecture_kafka.inventory_service.controller;

import com.event_driver_architecture_kafka.inventory_service.dto.ProductFilterCriteria;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductRequest;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductResponse;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductUpdateRequest;
import com.event_driver_architecture_kafka.inventory_service.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> getAllProducts(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "active", required = false) Boolean active,
            @RequestParam(value = "minStock", required = false) Integer minStock,
            @RequestParam(value = "maxStock", required = false) Integer maxStock,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice
    ) {
        ProductFilterCriteria criteria = new ProductFilterCriteria();
        criteria.setName(name);
        criteria.setActive(active);
        criteria.setMinStock(minStock);
        criteria.setMaxStock(maxStock);
        criteria.setMinPrice(minPrice);
        criteria.setMaxPrice(maxPrice);
        return productService.findAll(criteria);
    }

    @GetMapping("/{productId}")
    public ProductResponse getProductById(@PathVariable UUID productId) {
        return productService.findById(productId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@RequestBody @Valid ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{productId}")
    public ProductResponse updateProduct(@PathVariable UUID productId,
                                         @RequestBody @Valid ProductUpdateRequest request) {
        return productService.update(productId, request);
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable UUID productId) {
        productService.delete(productId);
    }
}

