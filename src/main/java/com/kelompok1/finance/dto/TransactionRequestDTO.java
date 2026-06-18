package com.kelompok1.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRequestDTO {

    @NotNull(message = "ID Kategori harus diisi")
    private Long categoryId;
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
}