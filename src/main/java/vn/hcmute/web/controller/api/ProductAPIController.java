package vn.hcmute.web.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.hcmute.web.entity.Category;
import vn.hcmute.web.entity.Product;
import vn.hcmute.web.model.ProductRequest;
import vn.hcmute.web.model.Response;
import vn.hcmute.web.service.ICategoryService;
import vn.hcmute.web.service.IProductService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Tag(name = "Product API", description = "CRUD RESTful APIs for Product")
public class ProductAPIController {

    private final IProductService productService;
    private final ICategoryService categoryService;

    @Operation(summary = "Get all products (optional keyword search or categoryId filter)")
    @GetMapping
    public ResponseEntity<Response> getAllProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        List<Product> products;
        if (categoryId != null) {
            products = productService.findByCategoryId(categoryId);
        } else if (keyword != null && !keyword.isBlank()) {
            products = productService.findByProductNameContaining(keyword.trim());
        } else {
            products = productService.findAll();
        }
        return ResponseEntity.ok(new Response(true, "Thanh cong", products));
    }

    @Operation(summary = "Get product by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Response> getProductById(@PathVariable Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Product voi id = " + id, null));
        }
        return ResponseEntity.ok(new Response(true, "Thanh cong", product.get()));
    }

    @Operation(summary = "Create a new product")
    @PostMapping
    public ResponseEntity<Response> addProduct(@Valid @RequestBody ProductRequest request) {
        Optional<Category> categoryOpt = categoryService.findById(request.getCategoryId());
        if (categoryOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Khong tim thay Category voi id = " + request.getCategoryId(), null));
        }

        Product product = new Product();
        mapRequestToProduct(request, product, categoryOpt.get());
        product.setCreateDate(LocalDateTime.now());

        Product saved = productService.save(product);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Them Product thanh cong", saved));
    }

    @Operation(summary = "Update an existing product")
    @PutMapping("/{id}")
    public ResponseEntity<Response> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Optional<Product> opt = productService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Product voi id = " + id, null));
        }
        Optional<Category> categoryOpt = categoryService.findById(request.getCategoryId());
        if (categoryOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Khong tim thay Category voi id = " + request.getCategoryId(), null));
        }

        Product product = opt.get();
        mapRequestToProduct(request, product, categoryOpt.get());
        Product updated = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Cap nhat Product thanh cong", updated));
    }

    @Operation(summary = "Delete a product by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Response> deleteProduct(@PathVariable Long id) {
        Optional<Product> opt = productService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Product voi id = " + id, null));
        }
        productService.deleteById(id);
        return ResponseEntity.ok(new Response(true, "Xoa Product thanh cong", opt.get()));
    }

    private void mapRequestToProduct(ProductRequest req, Product product, Category category) {
        product.setProductName(req.getProductName());
        product.setQuantity(req.getQuantity());
        product.setUnitPrice(req.getUnitPrice());
        product.setImages(req.getImages());
        product.setDescription(req.getDescription());
        product.setDiscount(req.getDiscount());
        product.setStatus(req.getStatus());
        product.setCategory(category);
    }
}
