
package ma.enset.inventoryservice.command.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.inventoryservice.enums.ProductStatus;

@Getter
@AllArgsConstructor
public class ProductStatusUpdatedEvent {
    private String id;
    private ProductStatus status;
}
