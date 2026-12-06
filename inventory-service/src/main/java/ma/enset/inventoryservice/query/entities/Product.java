package ma.enset.inventoryservice.query.entities;

import jakarta.persistence.*;
import lombok.*;

import ma.enset.inventoryservice.enums.ProductStatus;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    private String id;

    private String name;

    private BigDecimal price;

    private Integer quantity;

    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    private String categoryId;
}