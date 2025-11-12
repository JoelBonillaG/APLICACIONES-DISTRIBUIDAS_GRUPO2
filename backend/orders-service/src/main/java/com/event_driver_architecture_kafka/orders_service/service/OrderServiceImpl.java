package com.event_driver_architecture_kafka.orders_service.service;

import com.event_driver_architecture_kafka.common_domain.events.OrderCancelledEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCompletedEvent;
import com.event_driver_architecture_kafka.common_domain.events.OrderCreatedEvent;
import com.event_driver_architecture_kafka.orders_service.dto.OrderCancelRequest;
import com.event_driver_architecture_kafka.orders_service.dto.OrderCreateRequest;
import com.event_driver_architecture_kafka.orders_service.dto.OrderFilterCriteria;
import com.event_driver_architecture_kafka.orders_service.dto.OrderItemRequest;
import com.event_driver_architecture_kafka.orders_service.dto.OrderResponse;
import com.event_driver_architecture_kafka.orders_service.entity.Order;
import com.event_driver_architecture_kafka.orders_service.entity.OrderItem;
import com.event_driver_architecture_kafka.orders_service.entity.ProductLocal;
import com.event_driver_architecture_kafka.orders_service.enums.OrderStatus;
import com.event_driver_architecture_kafka.orders_service.exception.BusinessRuleException;
import com.event_driver_architecture_kafka.orders_service.exception.ResourceNotFoundException;
import com.event_driver_architecture_kafka.orders_service.mapper.OrderMapper;
import com.event_driver_architecture_kafka.orders_service.messaging.OrdersEventPublisher;
import com.event_driver_architecture_kafka.orders_service.repository.OrderRepository;
import com.event_driver_architecture_kafka.orders_service.repository.ProductLocalRepository;
import com.event_driver_architecture_kafka.orders_service.specification.OrderSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final String SOURCE = "orders-service";

    private final OrderRepository orderRepository;
    private final ProductLocalRepository productLocalRepository;
    private final OrderMapper orderMapper;
    private final OrdersEventPublisher eventPublisher;
    private final StockReconciliationService stockReconciliationService;

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findAll(OrderFilterCriteria filterCriteria) {
        var specification = OrderSpecifications.withFilters(
                filterCriteria.getCustomerName(),
                filterCriteria.getStatus(),
                filterCriteria.getCreatedFrom(),
                filterCriteria.getCreatedTo()
        );
        return orderRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse findById(UUID orderId) {
        return orderMapper.toResponse(findEntity(orderId));
    }

    @Override
    @Transactional
    public OrderResponse create(OrderCreateRequest request) {
        Map<UUID, ProductLocal> products = loadProducts(request.getItems());
        Order order = new Order()
                .setCustomerName(request.getCustomerName())
                .setStatus(OrderStatus.CREATED);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            ProductLocal product = products.get(itemRequest.getProductId());
            validateProductAvailability(product, itemRequest.getQuantity());
            BigDecimal price = product.getPrice();
            if (price == null) {
                throw new BusinessRuleException("El producto no tiene precio configurado.");
            }
            BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
            total = total.add(lineTotal);
            OrderItem orderItem = new OrderItem()
                    .setProductId(product.getId())
                    .setProductName(product.getName())
                    .setPrice(price)
                    .setQuantity(itemRequest.getQuantity());
            order.addItem(orderItem);
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);

        stockReconciliationService.decreaseLocalStock(request.getItems());

        publishOrderCreated(saved);
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse complete(UUID orderId) {
        Order order = findEntity(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessRuleException("Solo se pueden completar pedidos en estado creado.");
        }
        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        Order saved = orderRepository.save(order);

        publishOrderCompleted(saved);
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID orderId, OrderCancelRequest request) {
        Order order = findEntity(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessRuleException("Solo se pueden cancelar pedidos en estado creado.");
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancellationReason(request.getReason());
        Order saved = orderRepository.save(order);

        stockReconciliationService.restoreLocalStock(saved.getItems());

        publishOrderCancelled(saved);
        return orderMapper.toResponse(saved);
    }

    private Order findEntity(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("El pedido solicitado no existe."));
    }

    private Map<UUID, ProductLocal> loadProducts(List<OrderItemRequest> items) {
        List<UUID> ids = items.stream()
                .map(OrderItemRequest::getProductId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<UUID, ProductLocal> products = productLocalRepository.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(ProductLocal::getId, product -> product));
        for (UUID id : ids) {
            ProductLocal product = products.get(id);
            if (product == null || Boolean.FALSE.equals(product.getActive())) {
                throw new BusinessRuleException("El producto seleccionado no está disponible.");
            }
        }
        return products;
    }

    private void validateProductAvailability(ProductLocal product, int requestedQuantity) {
        if (product.getStock() == null) {
            throw new BusinessRuleException("El producto no tiene stock disponible.");
        }
        if (product.getStock() < requestedQuantity) {
            throw new BusinessRuleException("El stock es insuficiente para completar el pedido.");
        }
    }

    private void publishOrderCreated(Order order) {
        var payload = orderMapper.toOrderCreatedEvent(order);
        eventPublisher.publishOrderCreated(new OrderCreatedEvent(payload, SOURCE));
    }

    private void publishOrderCompleted(Order order) {
        var payload = orderMapper.toOrderCompletedEvent(order);
        eventPublisher.publishOrderCompleted(new OrderCompletedEvent(payload, SOURCE));
    }

    private void publishOrderCancelled(Order order) {
        var payload = orderMapper.toOrderCancelledEvent(order);
        // Log para verificar que el motivo se esté mapeando correctamente
        System.out.println("DEBUG - Publicando OrderCancelledEvent:");
        System.out.println("  - OrderId: " + order.getId());
        System.out.println("  - CancellationReason (Order): " + order.getCancellationReason());
        System.out.println("  - Reason (DTO): " + (payload != null ? payload.getReason() : "null"));
        eventPublisher.publishOrderCancelled(new OrderCancelledEvent(payload, SOURCE));
    }
}

