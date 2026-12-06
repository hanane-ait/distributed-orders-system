package ma.enset.orderservice.command.commands;

import lombok.*;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ActivateOrderCommand {

    @TargetAggregateIdentifier
    private String id;
}