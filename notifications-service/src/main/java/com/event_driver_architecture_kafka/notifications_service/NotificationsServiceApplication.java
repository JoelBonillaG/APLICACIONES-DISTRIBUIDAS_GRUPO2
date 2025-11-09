package com.event_driver_architecture_kafka.notifications_service;

import org.springframework.boot.SpringApplication;
import com.event_driver_architecture_kafka.notifications_service.config.NotificationsTopicsProperties;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
@EnableConfigurationProperties(NotificationsTopicsProperties.class)
public class NotificationsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationsServiceApplication.class, args);
	}

}
