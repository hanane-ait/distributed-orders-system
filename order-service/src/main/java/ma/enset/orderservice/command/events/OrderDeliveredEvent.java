package ma.enset.orderservice.command.events;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderDeliveredEvent {
    private String id;
}