package ma.enset.orderservice.command.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotBlank
    private String customerId;

    private LocalDate deliveryDate;

    @NotBlank
    private String deliveryAddress;

    @NotEmpty
    @Valid
    private List<OrderItemData> items;
}