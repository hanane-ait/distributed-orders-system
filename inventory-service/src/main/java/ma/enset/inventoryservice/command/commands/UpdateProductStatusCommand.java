package ma.enset.inventoryservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import ma.enset.inventoryservice.enums.ProductStatus;

@Getter
@AllArgsConstructor
public class UpdateProductStatusCommand {

    @TargetAggregateIdentifier
    private String id;

    private ProductStatus status;
}