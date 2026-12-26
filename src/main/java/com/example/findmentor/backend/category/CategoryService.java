package com.example.findmentor.backend.category;

import com.example.findmentor.backend.category.dto.CategoryResponse;
import com.example.findmentor.backend.category.dto.CreateCategoryRequest;
import com.example.findmentor.backend.category.dto.UpdateCategoryRequest;
import com.example.findmentor.backend.common.exception.CategoryAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    public CategoryService(CategoryRepository categoryRepository){
        this.categoryRepository = categoryRepository;
    }
    public List<CategoryResponse> getAllCategories(){
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(this::toResponse)
                .toList();

    }
    private  CategoryResponse toResponse(Category category) {
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        return response;
    }
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new CategoryAlreadyExistsException(
                    "Category with this name already exists"
            );
        }

        Category category = new Category();
        category.setName(request.getName().trim());

        Category savedCategory = categoryRepository.save(category);

        return new CategoryResponse(
                savedCategory.getId(),
                savedCategory.getName()
        );
    }
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category with id " + categoryId + " not found"
                ));

        String newName = request.getName().trim();

        if (!category.getName().equalsIgnoreCase(newName)
                && categoryRepository.existsByNameIgnoreCase(newName)) {
            throw new CategoryAlreadyExistsException(
                    "Category with this name already exists"
            );
        }

        category.setName(newName);

        Category updatedCategory = categoryRepository.save(category);

        return new CategoryResponse(
                updatedCategory.getId(),
                updatedCategory.getName()
        );
    }
    @Transactional
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category with id " + categoryId + " not found"
                ));

        categoryRepository.delete(category);
    }
}
