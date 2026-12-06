package ma.enset.customerservice.command.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public class CreateCustomerCommand {

    @TargetAggregateIdentifier
    private String id;

    private String name;
    private String address;
    private String email;
    private String phone;

    public CreateCustomerCommand(String id, String name,
                                 String address, String email,
                                 String phone) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
