package com.example.findmentor.backend.ad.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class CreateAdRequest {
    @NotBlank(message = "Title must not be blank")
    @Size(max = 150)
    private String title;
    @NotBlank(message = "Description must not be blank")
    private String description;
    @NotNull(message = "Price must not be null")
    @DecimalMin(value = "0.00", message = "Price must be greater than or equal to zero")
    private BigDecimal price;
    @NotNull(message = "Category id must not be null")
    @Positive
    private Long categoryId;

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
