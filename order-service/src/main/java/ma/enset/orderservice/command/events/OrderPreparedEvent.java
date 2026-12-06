package ma.enset.orderservice.command.events;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderPreparedEvent {
    private String id;
}