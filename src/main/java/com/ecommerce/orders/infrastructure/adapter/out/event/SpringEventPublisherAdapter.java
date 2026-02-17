package com.ecommerce.orders.infrastructure.adapter.out.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.ecommerce.orders.application.port.out.EventPublisher;
import com.ecommerce.orders.domain.event.DomainEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpringEventPublisherAdapter implements EventPublisher {

	private final ApplicationEventPublisher applicationEventPublisher;

	@Override
	public void publish(DomainEvent event) {
		log.info("Publishing event: {}", event.getClass().getSimpleName());
		applicationEventPublisher.publishEvent(event);
	}
}