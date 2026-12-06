package ma.enset.orderservice.command.events;

import lombok.*;

import ma.enset.orderservice.command.dto.OrderItemData;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreatedEvent {

    private String id;

    private String customerId;

    private LocalDateTime orderDate;

    private LocalDate deliveryDate;

    private String deliveryAddress;

    private List<OrderItemData> items;
}