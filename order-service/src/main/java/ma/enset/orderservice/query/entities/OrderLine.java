package ma.enset.orderservice.query.entities;

import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "order_lines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderLine {

    @Id
    private String id;

    private String productId;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal discount;
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

}