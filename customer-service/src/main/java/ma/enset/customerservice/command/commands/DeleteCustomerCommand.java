
package ma.enset.customerservice.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public class DeleteCustomerCommand {

    @TargetAggregateIdentifier
    private String id;

    public DeleteCustomerCommand(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
