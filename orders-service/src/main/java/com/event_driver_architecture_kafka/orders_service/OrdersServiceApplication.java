package com.event_driver_architecture_kafka.orders_service;

import org.springframework.boot.SpringApplication;
import com.event_driver_architecture_kafka.orders_service.config.OrdersTopicsProperties;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
@EnableConfigurationProperties(OrdersTopicsProperties.class)
public class OrdersServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrdersServiceApplication.class, args);
	}

}
