package com.event_driver_architecture_kafka.inventory_service.mapper;

import com.event_driver_architecture_kafka.common_domain.events.dto.ProductDto;
import com.event_driver_architecture_kafka.inventory_service.dto.ProductResponse;
import com.event_driver_architecture_kafka.inventory_service.entity.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductDto toEvent(Product product);

    ProductResponse toResponse(Product product);
}

