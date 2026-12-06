package ma.enset.inventoryservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class UpdateCategoryCommand {

    @TargetAggregateIdentifier
    private String id;

    private String name;
    private String description;
}