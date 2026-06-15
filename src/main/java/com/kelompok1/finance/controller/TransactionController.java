package com.kelompok1.finance.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kelompok1.finance.dto.DashboardSummaryDTO;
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

    // 1. ENDPOINT TOTAL SALDO
    // URL: GET http://localhost:8080/api/transactions/summary
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getSummary() {
        // TODO: Nanti ID 1L ini diganti otomatis dari Token JWT
        Long userId = 1L; 
        DashboardSummaryDTO summary = transactionService.getDashboardSummary(userId);
        return ResponseEntity.ok(summary);
    }

    // 2. ENDPOINT RIWAYAT TRANSAKSI
    // URL: GET http://localhost:8080/api/transactions
    @GetMapping
    public ResponseEntity<List<TransactionResponseDTO>> getAllTransactions() {
        // TODO: Nanti ID 1L ini diganti otomatis dari Token JWT
        Long userId = 1L;
        
        List<Transaction> transactions = transactionService.getTransactionsByUserId(userId);
        
        // Mengubah Entity menjadi DTO agar aman dikirim ke Frontend
        List<TransactionResponseDTO> responseDTOs = transactions.stream().map(tx -> {
            TransactionResponseDTO dto = new TransactionResponseDTO();
            dto.setId(tx.getId());
            dto.setCategoryName(tx.getCategory().getName());
            dto.setCategoryType(tx.getCategory().getType());
            dto.setAmount(tx.getAmount());
            dto.setDescription(tx.getDescription());
            dto.setTransactionDate(tx.getTransactionDate());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs);
    }
}