package com.event_driver_architecture_kafka.inventory_service.service;

import com.event_driver_architecture_kafka.common_domain.events.ProductCreatedEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductDeletedEvent;
import com.event_driver_architecture_kafka.common_domain.events.ProductUpdatedEvent;
import com.event_driver_architecture_kafka.common_domain.events.dto.ProductDto;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductFilterCriteria;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductRequest;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductResponse;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductUpdateRequest;
import com.event_driver_architecture_kafka.inventory_service.entity.Product;
import com.event_driver_architecture_kafka.inventory_service.exception.BusinessRuleException;
import com.event_driver_architecture_kafka.inventory_service.exception.ResourceNotFoundException;
import com.event_driver_architecture_kafka.inventory_service.mapper.ProductMapper;
import com.event_driver_architecture_kafka.inventory_service.messaging.InventoryEventPublisher;
import com.event_driver_architecture_kafka.inventory_service.repository.ProductRepository;
import com.event_driver_architecture_kafka.inventory_service.specification.ProductSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final String SOURCE = "inventory-service";

    private final ProductRepository productRepository;
    private final InventoryEventPublisher eventPublisher;
    private final ProductMapper productMapper;
    private final StockMonitor stockMonitor;

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(ProductFilterCriteria filterCriteria) {
        var specification = ProductSpecifications.withFilters(
                filterCriteria.getName(),
                filterCriteria.getActive(),
                filterCriteria.getMinStock(),
                filterCriteria.getMaxStock(),
                filterCriteria.getMinPrice(),
                filterCriteria.getMaxPrice()
        );
        return productRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        return productRepository.findById(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("El producto solicitado no existe."));
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        validateStockAndCriticalLevel(request.getStock(), request.getCriticalLevel());

        Product product = new Product()
                .setName(request.getName())
                .setDescription(request.getDescription())
                .setPrice(request.getPrice())
                .setStock(request.getStock())
                .setCriticalLevel(request.getCriticalLevel())
                .setActive(Boolean.TRUE.equals(request.getActive()));

        Product saved = productRepository.save(product);
        publishProductCreated(saved);
        stockMonitor.checkAndPublish(saved);
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProductResponse update(UUID id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El producto solicitado no existe."));

        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getStock() != null) {
            product.setStock(request.getStock());
        }
        if (request.getCriticalLevel() != null) {
            product.setCriticalLevel(request.getCriticalLevel());
        }
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }

        validateStockAndCriticalLevel(product.getStock(), product.getCriticalLevel());

        Product saved = productRepository.save(product);
        publishProductUpdated(saved);
        stockMonitor.checkAndPublish(saved);
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El producto solicitado no existe."));
        if (!Boolean.TRUE.equals(product.getActive())) {
            return;
        }
        product.setActive(false);
        Product saved = productRepository.save(product);
        publishProductDeleted(saved);
    }

    private void validateStockAndCriticalLevel(Integer stock, Integer criticalLevel) {
        if (stock != null && criticalLevel != null && criticalLevel > stock) {
            throw new BusinessRuleException("El nivel crítico no puede superar el stock actual.");
        }
    }

    private void publishProductCreated(Product product) {
        ProductDto payload = productMapper.toEvent(product);
        eventPublisher.publishProductCreated(new ProductCreatedEvent(payload, SOURCE));
    }

    private void publishProductUpdated(Product product) {
        ProductDto payload = productMapper.toEvent(product);
        eventPublisher.publishProductUpdated(new ProductUpdatedEvent(payload, SOURCE));
    }

    private void publishProductDeleted(Product product) {
        ProductDto payload = ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .active(product.getActive())
                .build();
        eventPublisher.publishProductDeleted(new ProductDeletedEvent(payload, SOURCE));
    }

}

