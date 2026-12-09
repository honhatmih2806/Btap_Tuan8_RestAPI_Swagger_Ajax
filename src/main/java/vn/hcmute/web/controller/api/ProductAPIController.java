package vn.hcmute.web.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.hcmute.web.entity.Category;
import vn.hcmute.web.entity.Product;
import vn.hcmute.web.model.ProductRequest;
import vn.hcmute.web.model.Response;
import vn.hcmute.web.service.ICategoryService;
import vn.hcmute.web.service.IProductService;
import vn.hcmute.web.service.IStorageService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Tag(name = "Product API", description = "CRUD RESTful APIs for Product (JSON & Multipart Upload)")
public class ProductAPIController {

    private final IProductService productService;
    private final ICategoryService categoryService;
    private final IStorageService storageService;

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

    @Operation(summary = "Get product by ID (GET)")
    @GetMapping("/{id}")
    public ResponseEntity<Response> getProductById(@PathVariable Long id) {
        Optional<Product> product = productService.findById(id);
        if (product.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Product voi id = " + id, null));
        }
        return ResponseEntity.ok(new Response(true, "Thanh cong", product.get()));
    }

    @Operation(summary = "Get product by ID (POST /getProduct)")
    @PostMapping("/getProduct")
    public ResponseEntity<Response> getProduct(@RequestParam("id") Long id) {
        return getProductById(id);
    }

    @Operation(summary = "Create a new product (JSON)")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> addProductJson(@Valid @RequestBody ProductRequest request) {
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

    @Operation(summary = "Add product with MultipartFile upload (POST /addProduct)")
    @PostMapping(path = "/addProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addProductMultipart(
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam(value = "description", defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {
        Optional<Category> categoryOpt = categoryService.findById(categoryId);
        if (categoryOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Khong tim thay Category voi id = " + categoryId, null));
        }

        Product product = new Product();
        product.setProductName(productName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description);
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCategory(categoryOpt.get());
        product.setCreateDate(LocalDateTime.now());

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, filename);
            product.setImages("/api/product/images/" + filename);
        }

        Product saved = productService.save(product);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Them Product thanh cong", saved));
    }

    @Operation(summary = "Update an existing product (JSON)")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> updateProductJson(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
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

    @Operation(summary = "Update product with MultipartFile upload (PUT /updateProduct)")
    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateProductMultipart(
            @RequestParam("productId") Long productId,
            @RequestParam("productName") String productName,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam("unitPrice") Double unitPrice,
            @RequestParam(value = "discount", defaultValue = "0") Double discount,
            @RequestParam(value = "description", defaultValue = "") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
            @RequestParam(value = "status", defaultValue = "1") Short status) {
        Optional<Product> opt = productService.findById(productId);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Product voi id = " + productId, null));
        }
        Optional<Category> categoryOpt = categoryService.findById(categoryId);
        if (categoryOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Khong tim thay Category voi id = " + categoryId, null));
        }

        Product product = opt.get();
        product.setProductName(productName);
        product.setUnitPrice(unitPrice);
        product.setDiscount(discount);
        product.setDescription(description);
        product.setQuantity(quantity);
        product.setStatus(status);
        product.setCategory(categoryOpt.get());

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = storageService.getStorageFilename(imageFile, UUID.randomUUID().toString());
            storageService.store(imageFile, filename);
            product.setImages("/api/product/images/" + filename);
        }

        Product updated = productService.save(product);
        return ResponseEntity.ok(new Response(true, "Cap nhat Product thanh cong", updated));
    }

    @Operation(summary = "Delete a product by ID (DELETE /{id})")
    @DeleteMapping("/{id}")
    public ResponseEntity<Response> deleteProductById(@PathVariable Long id) {
        Optional<Product> opt = productService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Product voi id = " + id, null));
        }
        productService.deleteById(id);
        return ResponseEntity.ok(new Response(true, "Xoa Product thanh cong", opt.get()));
    }

    @Operation(summary = "Delete product (DELETE /deleteProduct?productId=...)")
    @DeleteMapping("/deleteProduct")
    public ResponseEntity<Response> deleteProduct(@RequestParam("productId") Long productId) {
        return deleteProductById(productId);
    }

    @GetMapping("/images/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveImage(@PathVariable String filename) {
        Resource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }

    private void mapRequestToProduct(ProductRequest req, Product product, Category category) {
        product.setProductName(req.getProductName());
        product.setQuantity(req.getQuantity());
        product.setUnitPrice(req.getUnitPrice());
        if (req.getImages() != null) {
            product.setImages(req.getImages());
        }
        product.setDescription(req.getDescription());
        product.setDiscount(req.getDiscount());
        product.setStatus(req.getStatus());
        product.setCategory(category);
    }
}
