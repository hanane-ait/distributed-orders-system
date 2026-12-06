package ma.enset.orderservice.messaging.kafka;

import lombok.RequiredArgsConstructor;

import ma.enset.orderservice.command.events.*;

import org.axonframework.eventhandling.EventHandler;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventPublisher {

    private static final String TOPIC = "order-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @EventHandler
    public void on(OrderCreatedEvent event) {
        publish(event.getId(), event);
    }

    @EventHandler
    public void on(OrderActivatedEvent event) {
        publish(event.getId(), event);
    }

    @EventHandler
    public void on(OrderAbandonedEvent event) {
        publish(event.getId(), event);
    }

    @EventHandler
    public void on(OrderPreparedEvent event) {
        publish(event.getId(), event);
    }

    @EventHandler
    public void on(OrderShippedEvent event) {
        publish(event.getId(), event);
    }

    @EventHandler
    public void on(OrderDeliveredEvent event) {
        publish(event.getId(), event);
    }

    private void publish(String orderId, Object event) {

        kafkaTemplate.send(TOPIC, orderId, event);
    }
}