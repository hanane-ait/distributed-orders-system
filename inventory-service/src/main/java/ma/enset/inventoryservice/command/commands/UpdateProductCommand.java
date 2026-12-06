package ma.enset.inventoryservice.command.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class UpdateProductCommand {

    @TargetAggregateIdentifier
    private String id;

    private String name;
    private BigDecimal price;
    private Integer quantity;
    private String categoryId;
}