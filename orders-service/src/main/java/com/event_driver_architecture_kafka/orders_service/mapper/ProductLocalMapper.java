package com.event_driver_architecture_kafka.orders_service.mapper;

import com.event_driver_architecture_kafka.orders_service.dto.ProductLocalResponse;
import com.event_driver_architecture_kafka.orders_service.entity.ProductLocal;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductLocalMapper {

    ProductLocalResponse toResponse(ProductLocal product);
}

