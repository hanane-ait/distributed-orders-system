
package ma.enset.inventoryservice.command.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.inventoryservice.enums.ProductStatus;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ProductCreatedEvent {
    private String id;
    private String name;
    private BigDecimal price;
    private Integer quantity;
    private ProductStatus status;
    private String categoryId;
}
