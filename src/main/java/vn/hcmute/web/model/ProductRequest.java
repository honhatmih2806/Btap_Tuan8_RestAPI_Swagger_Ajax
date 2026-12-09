package vn.hcmute.web.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {
    @NotBlank(message = "Product name is required")
    private String productName;

    @Min(value = 0, message = "Quantity must be >= 0")
    private int quantity;

    @Min(value = 0, message = "Unit price must be >= 0")
    private double unitPrice;

    private String images;
    private String description;
    private double discount;
    private short status = 1;

    @NotNull(message = "Category ID is required")
    private Long categoryId;
}
