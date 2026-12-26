
package com.example.findmentor.backend.category;

import com.example.findmentor.backend.category.dto.CategoryResponse;
import com.example.findmentor.backend.category.dto.CreateCategoryRequest;
import com.example.findmentor.backend.category.dto.UpdateCategoryRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/categories")
@RestController
@Tag(
        name = "Categories",
        description = "Endpoints for retrieving and managing ad categories"
)
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Operation(
            summary = "Get all categories",
            description = "Returns a list of all available ad categories."
    )
    @GetMapping
    public List<CategoryResponse> getAllCategories() {
        return categoryService.getAllCategories();
    }

    @Operation(
            summary = "Create a category",
            description = "Creates a new ad category. Requires administrator privileges."
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {

        return categoryService.createCategory(request);
    }

    @Operation(
            summary = "Update a category",
            description = "Updates an existing category. Requires administrator privileges."
    )
    @PutMapping("/{categoryId}")
    public CategoryResponse updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody UpdateCategoryRequest request) {

        return categoryService.updateCategory(categoryId, request);
    }

    @Operation(
            summary = "Delete a category",
            description = "Deletes an existing category. Requires administrator privileges."
    )
    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long categoryId) {
        categoryService.deleteCategory(categoryId);
    }
}
