package com.kelompok1.finance.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kelompok1.finance.dto.TransactionRequestDTO;
import com.kelompok1.finance.dto.TransactionResponseDTO;
import com.kelompok1.finance.entity.Category;
import com.kelompok1.finance.entity.Transaction;
import com.kelompok1.finance.entity.User;
import com.kelompok1.finance.repository.CategoryRepository;
import com.kelompok1.finance.repository.UserRepository;
import com.kelompok1.finance.service.TransactionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    // Repository ini dipanggil di controller HANYA untuk membantu konversi DTO->Entity. 
    // Di proyek skala besar, konversi ini idealnya dilakukan di Service atau menggunakan MapStruct.
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public TransactionController(TransactionService transactionService, 
                                 CategoryRepository categoryRepository, 
                                 UserRepository userRepository) {
        this.transactionService = transactionService;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(
            @Valid @RequestBody TransactionRequestDTO requestDTO) {

        // TODO: Saat JWT sudah jadi, hapus baris di bawah ini dan ambil ID dari Token.
        // Untuk sekarang, kita paksakan menggunakan User dengan ID 1 (hardcode) untuk testing.
        User user = userRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan! (Buat user manual dulu di DBeaver)"));

        Category category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Kategori tidak ditemukan!"));

        // Konversi DTO ke Entity
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setCategory(category);
        transaction.setAmount(requestDTO.getAmount());
        transaction.setDescription(requestDTO.getDescription());
        transaction.setTransactionDate(requestDTO.getTransactionDate());

        // Simpan via Service
        Transaction savedTransaction = transactionService.createTransaction(transaction);

        // Konversi Entity ke Response DTO
        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setId(savedTransaction.getId());
        responseDTO.setCategoryName(category.getName());
        responseDTO.setCategoryType(category.getType());
        responseDTO.setAmount(savedTransaction.getAmount());
        responseDTO.setDescription(savedTransaction.getDescription());
        responseDTO.setTransactionDate(savedTransaction.getTransactionDate());

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }
}