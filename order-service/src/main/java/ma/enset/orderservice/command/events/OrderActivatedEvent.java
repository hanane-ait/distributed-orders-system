package ma.enset.orderservice.command.events;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderActivatedEvent {
    private String id;
}