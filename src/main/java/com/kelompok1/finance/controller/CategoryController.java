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

@RestController // Menandakan class ini adalah API endpoints yang mengembalikan JSON
@RequestMapping("/api/categories") // URL dasar untuk semua endpoint di class ini
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Endpoint GET: Mengambil semua kategori (URL: GET /api/categories)
    @GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        
        // Mengubah list Entity menjadi list DTO
        List<CategoryResponseDTO> responseDTOs = categories.stream().map(cat -> {
            CategoryResponseDTO dto = new CategoryResponseDTO();
            dto.setId(cat.getId());
            dto.setName(cat.getName());
            dto.setType(cat.getType());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs); // Status 200 OK
    }

    // Endpoint POST: Menambah kategori baru (URL: POST /api/categories)
    @PostMapping
    public ResponseEntity<CategoryResponseDTO> createCategory(
            // @Valid akan mengaktifkan pengecekan @NotBlank di DTO
            // @RequestBody mengambil data JSON yang dikirim oleh frontend
            @Valid @RequestBody CategoryRequestDTO requestDTO) {

        // 1. Ubah DTO menjadi Entity untuk dikirim ke Service
        Category newCategory = new Category();
        newCategory.setName(requestDTO.getName());
        newCategory.setType(requestDTO.getType());

        // 2. Simpan via Service
        Category savedCategory = categoryService.createCategory(newCategory);

        // 3. Ubah kembali Entity yang sudah tersimpan menjadi Response DTO
        CategoryResponseDTO responseDTO = new CategoryResponseDTO();
        responseDTO.setId(savedCategory.getId());
        responseDTO.setName(savedCategory.getName());
        responseDTO.setType(savedCategory.getType());

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO); // Status 201 Created
    }
}