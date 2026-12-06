package ma.enset.inventoryservice.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetProductByIdQuery {
    private String id;
}