package ma.enset.orderservice.query.queries;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class GetOrdersByCustomerQuery {

    private String customerId;
}