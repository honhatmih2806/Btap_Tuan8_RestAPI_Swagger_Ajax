package vn.hcmute.web.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.hcmute.web.entity.Category;
import vn.hcmute.web.model.Response;
import vn.hcmute.web.service.ICategoryService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
@Tag(name = "Category API", description = "CRUD RESTful APIs for Category")
public class CategoryAPIController {

    private final ICategoryService categoryService;

    @Operation(summary = "Get all categories (optional keyword search)")
    @GetMapping
    public ResponseEntity<Response> getAllCategories(@RequestParam(required = false) String keyword) {
        List<Category> categories = (keyword == null || keyword.isBlank())
                ? categoryService.findAll()
                : categoryService.findByCategoryNameContaining(keyword.trim());
        return ResponseEntity.ok(new Response(true, "Thanh cong", categories));
    }

    @Operation(summary = "Get category by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Response> getCategoryById(@PathVariable Long id) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Category voi id = " + id, null));
        }
        return ResponseEntity.ok(new Response(true, "Thanh cong", category.get()));
    }

    @Operation(summary = "Create a new category")
    @PostMapping
    public ResponseEntity<Response> addCategory(@Valid @RequestBody Category category) {
        Optional<Category> existing = categoryService.findByCategoryName(category.getCategoryName());
        if (existing.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Category da ton tai trong he thong", null));
        }
        category.setCategoryId(null);
        Category saved = categoryService.save(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Response(true, "Them Category thanh cong", saved));
    }

    @Operation(summary = "Update an existing category")
    @PutMapping("/{id}")
    public ResponseEntity<Response> updateCategory(@PathVariable Long id, @Valid @RequestBody Category request) {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Category voi id = " + id, null));
        }
        Category category = opt.get();
        category.setCategoryName(request.getCategoryName());
        category.setIcon(request.getIcon());
        Category updated = categoryService.save(category);
        return ResponseEntity.ok(new Response(true, "Cap nhat Category thanh cong", updated));
    }

    @Operation(summary = "Delete a category by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Response> deleteCategory(@PathVariable Long id) {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new Response(false, "Khong tim thay Category voi id = " + id, null));
        }
        categoryService.deleteById(id);
        return ResponseEntity.ok(new Response(true, "Xoa Category thanh cong", opt.get()));
    }
}
