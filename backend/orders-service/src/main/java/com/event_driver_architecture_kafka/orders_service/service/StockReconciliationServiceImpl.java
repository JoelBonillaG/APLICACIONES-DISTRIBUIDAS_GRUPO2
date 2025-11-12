package com.event_driver_architecture_kafka.orders_service.service;

import com.event_driver_architecture_kafka.orders_service.dto.OrderItemRequest;
import com.event_driver_architecture_kafka.orders_service.entity.OrderItem;
import com.event_driver_architecture_kafka.orders_service.entity.ProductLocal;
import com.event_driver_architecture_kafka.orders_service.exception.BusinessRuleException;
import com.event_driver_architecture_kafka.orders_service.repository.ProductLocalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockReconciliationServiceImpl implements StockReconciliationService {

    private final ProductLocalRepository productLocalRepository;

    @Override
    @Transactional
    public void decreaseLocalStock(List<OrderItemRequest> items) {
        Map<UUID, ProductLocal> products = loadProducts(
                items.stream().map(OrderItemRequest::getProductId).toList());
        for (OrderItemRequest item : items) {
            ProductLocal product = products.get(item.getProductId());
            if (product == null) {
                continue;
            }
            int current = product.getStock() != null ? product.getStock() : 0;
            int updated = current - item.getQuantity();
            if (updated < 0) {
                log.warn("Stock local del producto {} quedaría negativo, ajustando a cero.", product.getId());
                updated = 0;
            }
            product.setStock(updated);
        }
        productLocalRepository.saveAll(products.values());
    }

    @Override
    @Transactional
    public void restoreLocalStock(List<OrderItem> items) {
        Map<UUID, ProductLocal> products = loadProducts(
                items.stream().map(OrderItem::getProductId).toList());
        for (OrderItem item : items) {
            ProductLocal product = products.get(item.getProductId());
            if (product == null) {
                continue;
            }
            int current = product.getStock() != null ? product.getStock() : 0;
            product.setStock(current + item.getQuantity());
        }
        productLocalRepository.saveAll(products.values());
    }

    private Map<UUID, ProductLocal> loadProducts(List<UUID> productIds) {
        if (productIds.isEmpty()) {
            return Map.of();
        }
        List<ProductLocal> products = productLocalRepository.findAllById(productIds);
        int expected = (int) productIds.stream().distinct().count();
        if (products.size() != expected) {
            throw new BusinessRuleException("Algunos productos no se encuentran en la caché local.");
        }
        return products.stream().collect(Collectors.toMap(ProductLocal::getId, product -> product));
    }
}

