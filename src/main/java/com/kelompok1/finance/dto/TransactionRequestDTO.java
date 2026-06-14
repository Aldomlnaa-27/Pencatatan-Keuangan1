package com.kelompok1.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRequestDTO {

    @NotNull(message = "ID Kategori harus diisi")
    private Long categoryId;

    // Frontend cukup mengirim nominalnya, validasi nilai minus dilakukan di sini!
    @NotNull(message = "Jumlah uang harus diisi")
    @DecimalMin(value = "1.0", message = "Jumlah transaksi minimal Rp 1")
    private BigDecimal amount;

    private String description;

    @NotNull(message = "Tanggal transaksi harus diisi")
    private LocalDate transactionDate;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    // Kenapa userId tidak ada di sini?
    // Karena ID mahasiswa akan kita ambil secara rahasia dan aman dari Token JWT nanti,
    // BUKAN dari inputan frontend yang bisa dimanipulasi orang nakal.

    // Ingat: Klik kanan -> Source Action -> Generate Getters and Setters
    
}