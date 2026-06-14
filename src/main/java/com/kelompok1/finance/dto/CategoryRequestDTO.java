package com.kelompok1.finance.dto;

import jakarta.validation.constraints.NotBlank;

public class CategoryRequestDTO {

    // @NotBlank memastikan frontend tidak mengirim data kosong
    @NotBlank(message = "Nama kategori tidak boleh kosong")
    private String name;

    @NotBlank(message = "Tipe kategori harus diisi (INCOME/EXPENSE)")
    private String type;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    // Ingat: Klik kanan -> Source Action -> Generate Getters and Setters
    
}