package com.kelompok1.finance.service;

import com.kelompok1.finance.entity.Category;
import com.kelompok1.finance.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service // Wajib ditambahkan agar Spring Boot tahu ini adalah class Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Ini namanya Dependency Injection (Constructor Injection). 
    // Cara terbaik dan paling aman untuk memanggil repository di Spring Boot.
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Fungsi untuk mengambil semua kategori
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Fungsi untuk menyimpan kategori baru
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }
}