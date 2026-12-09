package vn.hcmute.web.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @NotBlank(message = "Product name is required")
    @Column(nullable = false, length = 300)
    private String productName;

    @Min(value = 0, message = "Quantity must be >= 0")
    @Column(nullable = false)
    private int quantity;

    @Min(value = 0, message = "Unit price must be >= 0")
    @Column(nullable = false)
    private double unitPrice;

    @Column(length = 500)
    private String images;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private double discount;

    @Column(nullable = false)
    private LocalDateTime createDate = LocalDateTime.now();

    @Column(nullable = false)
    private short status = 1;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}
