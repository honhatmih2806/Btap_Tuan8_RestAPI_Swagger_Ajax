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
import vn.hcmute.web.model.Response;
import vn.hcmute.web.service.ICategoryService;
import vn.hcmute.web.service.IStorageService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
@Tag(name = "Category API", description = "CRUD RESTful APIs for Category (JSON & Multipart Upload)")
public class CategoryAPIController {

    private final ICategoryService categoryService;
    private final IStorageService storageService;

    @Operation(summary = "Get all categories (optional keyword search)")
    @GetMapping
    public ResponseEntity<Response> getAllCategory(@RequestParam(required = false) String keyword) {
        List<Category> categories = (keyword == null || keyword.isBlank())
                ? categoryService.findAll()
                : categoryService.findByCategoryNameContaining(keyword.trim());
        return ResponseEntity.ok(new Response(true, "Thanh cong", categories));
    }

    @Operation(summary = "Get category by ID (GET)")
    @GetMapping("/{id}")
    public ResponseEntity<Response> getCategoryById(@PathVariable Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Category voi id = " + id, null));
        }
        return ResponseEntity.ok(new Response(true, "Thanh cong", category.get()));
    }

    @Operation(summary = "Get category by ID (POST /getCategory theo huong dan)")
    @PostMapping("/getCategory")
    public ResponseEntity<Response> getCategory(@RequestParam("id") Long id) {
        return getCategoryById(id);
    }

    @Operation(summary = "Create a new category (JSON)")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> addCategoryJson(@Valid @RequestBody Category category) {
        if (categoryService.findByCategoryName(category.getCategoryName()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Category da ton tai trong he thong", null));
        }
        category.setCategoryId(null);
        Category saved = categoryService.save(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Them Category thanh cong", saved));
    }

    @Operation(summary = "Add category with MultipartFile upload (POST /addCategory)")
    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> addCategory(
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> optCategory = categoryService.findByCategoryName(categoryName);
        if (optCategory.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Category da ton tai trong he thong", optCategory.get()));
        }
        Category category = new Category();
        if (icon != null && !icon.isEmpty()) {
            String filename = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, filename);
            category.setIcon("/api/category/images/" + filename);
        }
        category.setCategoryName(categoryName);
        categoryService.save(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Them Thanh cong", category));
    }

    @Operation(summary = "Update an existing category (JSON)")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> updateCategoryJson(@PathVariable Long id, @Valid @RequestBody Category request) {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Category voi id = " + id, null));
        }
        Category category = opt.get();
        category.setCategoryName(request.getCategoryName());
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        Category updated = categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Cap nhat Category thanh cong", updated));
    }

    @Operation(summary = "Update category with MultipartFile upload (PUT /updateCategory)")
    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> updateCategory(
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        Optional<Category> optCategory = categoryService.findById(categoryId);
        if (optCategory.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Khong tim thay Category", null));
        }
        Category category = optCategory.get();
        if (icon != null && !icon.isEmpty()) {
            String filename = storageService.getStorageFilename(icon, UUID.randomUUID().toString());
            storageService.store(icon, filename);
            category.setIcon("/api/category/images/" + filename);
        }
        category.setCategoryName(categoryName);
        categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Cap nhat Thanh cong", category));
    }

    @Operation(summary = "Delete a category by ID (DELETE /{id})")
    @DeleteMapping("/{id}")
    public ResponseEntity<Response> deleteCategoryById(@PathVariable Long id) {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Category voi id = " + id, null));
        }
        categoryService.deleteById(id);
        return ResponseEntity.ok(new Response(true, "Xoa Category thanh cong", opt.get()));
    }

    @Operation(summary = "Delete category (DELETE /deleteCategory?categoryId=...)")
    @DeleteMapping("/deleteCategory")
    public ResponseEntity<Response> deleteCategory(@RequestParam("categoryId") Long categoryId) {
        return deleteCategoryById(categoryId);
    }

    @GetMapping("/images/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveImage(@PathVariable String filename) {
        Resource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }
}
