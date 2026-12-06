
package ma.enset.orderservice.messaging.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import ma.enset.orderservice.command.events.*;
import ma.enset.orderservice.command.dto.OrderItemData;

import org.axonframework.eventhandling.EventHandler;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private static final String EVENT_TOPIC = "order-events";
    private static final String ANALYTICS_TOPIC = "orders";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // ORDER CREATED
    @EventHandler
    public void on(OrderCreatedEvent event) {

        // 1. Publish the original Axon event
        publish(event.getId(), event);

        // 2. Calculate total amount
        BigDecimal totalAmount = BigDecimal.ZERO;

        if (event.getItems() != null) {

            for (OrderItemData item : event.getItems()) {

                BigDecimal discount = item.getDiscount() == null
                        ? BigDecimal.ZERO
                        : item.getDiscount();

                BigDecimal priceAfterDiscount =
                        item.getUnitPrice().multiply(
                                BigDecimal.ONE.subtract(discount)
                        );

                BigDecimal lineTotal =
                        priceAfterDiscount.multiply(
                                BigDecimal.valueOf(item.getQuantity())
                        );

                totalAmount = totalAmount.add(lineTotal);
            }
        }

        // 3. Create a final variable for the lambda
        final BigDecimal calculatedTotal = totalAmount;

        // 4. Create analytics event
        OrderAnalyticsEvent analyticsEvent =
                new OrderAnalyticsEvent(
                        event.getId(),
                        calculatedTotal
                );

        // 5. Publish analytics event to Kafka
        kafkaTemplate.send(
                ANALYTICS_TOPIC,
                event.getId(),
                analyticsEvent
        ).whenComplete((result, exception) -> {

            if (exception == null) {

                log.info(
                        "Order {} sent to analytics. Total amount: {}",
                        event.getId(),
                        calculatedTotal
                );

            } else {

                log.error(
                        "Failed to publish order {} to analytics",
                        event.getId(),
                        exception
                );
            }
        });
    }

    // ORDER ACTIVATED
    @EventHandler
    public void on(OrderActivatedEvent event) {
        publish(event.getId(), event);
    }

    // ORDER ABANDONED
    @EventHandler
    public void on(OrderAbandonedEvent event) {
        publish(event.getId(), event);
    }

    // ORDER PREPARED
    @EventHandler
    public void on(OrderPreparedEvent event) {
        publish(event.getId(), event);
    }

    // ORDER SHIPPED
    @EventHandler
    public void on(OrderShippedEvent event) {
        publish(event.getId(), event);
    }

    // ORDER DELIVERED
    @EventHandler
    public void on(OrderDeliveredEvent event) {
        publish(event.getId(), event);
    }

    // COMMON PUBLISH METHOD
    private void publish(String orderId, Object event) {

        kafkaTemplate.send(
                EVENT_TOPIC,
                orderId,
                event
        ).whenComplete((result, exception) -> {

            if (exception == null) {
                log.info(
                        "Order event published. Order ID: {}",
                        orderId
                );
            } else {
                log.error(
                        "Failed to publish order event: {}",
                        orderId,
                        exception
                );
            }
        });
    }
}
