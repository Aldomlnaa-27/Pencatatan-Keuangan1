package com.kelompok1.finance.controller;

import com.kelompok1.finance.dto.CategoryRequestDTO;
import com.kelompok1.finance.dto.CategoryResponseDTO;
import com.kelompok1.finance.entity.Category;
import com.kelompok1.finance.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController 
@RequestMapping("/api/categories") 
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }


    @GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        

        List<CategoryResponseDTO> responseDTOs = categories.stream().map(cat -> {
            CategoryResponseDTO dto = new CategoryResponseDTO();
            dto.setId(cat.getId());
            dto.setName(cat.getName());
            dto.setType(cat.getType());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs); // Status 200 OK
    }


    @PostMapping
    public ResponseEntity<CategoryResponseDTO> createCategory(
            @Valid @RequestBody CategoryRequestDTO requestDTO) {

        Category newCategory = new Category();
        newCategory.setName(requestDTO.getName());
        newCategory.setType(requestDTO.getType());
        Category savedCategory = categoryService.createCategory(newCategory);
        CategoryResponseDTO responseDTO = new CategoryResponseDTO();
        responseDTO.setId(savedCategory.getId());
        responseDTO.setName(savedCategory.getName());
        responseDTO.setType(savedCategory.getType());

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO); 
    }
}