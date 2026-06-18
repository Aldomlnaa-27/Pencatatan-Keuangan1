package com.kelompok1.finance.service;

import com.kelompok1.finance.entity.Category;
import com.kelompok1.finance.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service 
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }
}