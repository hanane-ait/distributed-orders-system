
package ma.enset.customerservice.command.events;

public class CustomerDeletedEvent {

    private String id;

    public CustomerDeletedEvent(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
