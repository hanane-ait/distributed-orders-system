
package ma.enset.inventoryservice.command.events;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CategoryUpdatedEvent {
    private String id;
    private String name;
    private String description;
}
