package ma.enset.orderservice.command.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemData {

    private String productId;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal discount;
}