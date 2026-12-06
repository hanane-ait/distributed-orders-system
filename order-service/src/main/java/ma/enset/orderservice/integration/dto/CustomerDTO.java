package ma.enset.orderservice.integration.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {

    private String id;
    private String name;
    private String address;
    private String email;
    private String phone;
}