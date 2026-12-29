
package com.example.findmentor.backend.category;

import com.example.findmentor.backend.category.dto.CategoryResponse;
import com.example.findmentor.backend.category.dto.CreateCategoryRequest;
import com.example.findmentor.backend.category.dto.UpdateCategoryRequest;
import com.example.findmentor.backend.common.exception.CategoryAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void getAllCategories_shouldReturnAllCategories() {
        Category category1 = createCategory(1L, "Programming");
        Category category2 = createCategory(2L, "Mathematics");

        when(categoryRepository.findAll())
                .thenReturn(List.of(category1, category2));

        List<CategoryResponse> result =
                categoryService.getAllCategories();

        assertEquals(2, result.size());
        assertEquals("Programming", result.get(0).getName());
        assertEquals("Mathematics", result.get(1).getName());

        verify(categoryRepository).findAll();
    }

    @Test
    void createCategory_shouldCreateCategorySuccessfully() {
        CreateCategoryRequest request = new CreateCategoryRequest();
        request.setName(" Programming ");

        Category savedCategory = createCategory(1L, "Programming");

        when(categoryRepository.existsByNameIgnoreCase("Programming"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenReturn(savedCategory);

        CategoryResponse result = categoryService.createCategory(request);

        assertEquals(1L, result.getId());
        assertEquals("Programming", result.getName());

        verify(categoryRepository).existsByNameIgnoreCase("Programming");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategory_shouldThrowException_whenCategoryAlreadyExists() {
        CreateCategoryRequest request = new CreateCategoryRequest();
        request.setName("Programming");

        when(categoryRepository.existsByNameIgnoreCase("Programming"))
                .thenReturn(true);

        assertThrows(
                CategoryAlreadyExistsException.class,
                () -> categoryService.createCategory(request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategory_shouldUpdateCategorySuccessfully() {
        Long categoryId = 1L;

        Category category = createCategory(categoryId, "Programming");

        UpdateCategoryRequest request = new UpdateCategoryRequest();
        request.setName("Software Development");

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse result =
                categoryService.updateCategory(categoryId, request);

        assertEquals(categoryId, result.getId());
        assertEquals("Software Development", result.getName());

        verify(categoryRepository).findById(categoryId);
        verify(categoryRepository).save(category);
        verify(categoryRepository)
                .existsByNameIgnoreCase("Software Development");
    }

    @Test
    void updateCategory_shouldThrowException_whenCategoryDoesNotExist() {
        Long categoryId = 10L;

        UpdateCategoryRequest request = new UpdateCategoryRequest();
        request.setName("Programming");

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.updateCategory(categoryId, request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategory_shouldThrowException_whenNewNameAlreadyExists() {
        Long categoryId = 1L;

        Category category = createCategory(categoryId, "Programming");

        UpdateCategoryRequest request = new UpdateCategoryRequest();
        request.setName("Mathematics");

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByNameIgnoreCase("Mathematics"))
                .thenReturn(true);

        assertThrows(
                CategoryAlreadyExistsException.class,
                () -> categoryService.updateCategory(categoryId, request)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void deleteCategory_shouldDeleteCategorySuccessfully() {
        Long categoryId = 1L;

        Category category = createCategory(categoryId, "Programming");

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.of(category));

        categoryService.deleteCategory(categoryId);

        verify(categoryRepository).findById(categoryId);
        verify(categoryRepository).delete(category);
    }

    @Test
    void deleteCategory_shouldThrowException_whenCategoryDoesNotExist() {
        Long categoryId = 10L;

        when(categoryRepository.findById(categoryId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.deleteCategory(categoryId)
        );

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    private Category createCategory(Long id, String name) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        return category;
    }
}
