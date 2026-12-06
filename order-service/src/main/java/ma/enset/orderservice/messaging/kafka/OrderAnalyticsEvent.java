
package ma.enset.orderservice.messaging.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderAnalyticsEvent {

    private String orderId;

    private BigDecimal totalAmount;
}
