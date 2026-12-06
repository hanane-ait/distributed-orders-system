
package ma.enset.customerservice.query.queries;

public class GetCustomerByIdQuery {

    private String id;

    public GetCustomerByIdQuery(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
