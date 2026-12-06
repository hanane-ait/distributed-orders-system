package ma.enset.orderservice.query.queries;

import lombok.*;

import ma.enset.orderservice.enums.OrderStatus;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class GetOrdersByStatusQuery {

    private OrderStatus status;
}