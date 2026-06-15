package com.kelompok1.finance.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public TransactionController(TransactionService transactionService, 
                                 CategoryRepository categoryRepository, 
                                 UserRepository userRepository) {
        this.transactionService = transactionService;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // Method bantuan super rahasia untuk mengambil User yang sedang login
    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName(); // Mengambil email dari dalam token JWT
        
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Akses Ditolak: User tidak valid!"));
    }

    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(
            @Valid @RequestBody TransactionRequestDTO requestDTO) {

        // 1. Ambil data user otomatis dari Token (TIDAK ADA LAGI HARDCODE 1L!)
        User currentUser = getAuthenticatedUser();

        Category category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Kategori tidak ditemukan!"));

        Transaction transaction = new Transaction();
        transaction.setUser(currentUser); // Set user dinamis
        transaction.setCategory(category);
        transaction.setAmount(requestDTO.getAmount());
        transaction.setDescription(requestDTO.getDescription());
        transaction.setTransactionDate(requestDTO.getTransactionDate());

        Transaction savedTransaction = transactionService.createTransaction(transaction);

        TransactionResponseDTO responseDTO = new TransactionResponseDTO();
        responseDTO.setId(savedTransaction.getId());
        responseDTO.setCategoryName(category.getName());
        responseDTO.setCategoryType(category.getType());
        responseDTO.setAmount(savedTransaction.getAmount());
        responseDTO.setDescription(savedTransaction.getDescription());
        responseDTO.setTransactionDate(savedTransaction.getTransactionDate());

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getSummary() {
        // Ambil ID dari user yang sedang login
        User currentUser = getAuthenticatedUser();
        
        DashboardSummaryDTO summary = transactionService.getDashboardSummary(currentUser.getId());
        return ResponseEntity.ok(summary);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponseDTO>> getAllTransactions() {
        // Ambil ID dari user yang sedang login
        User currentUser = getAuthenticatedUser();
        
        List<Transaction> transactions = transactionService.getTransactionsByUserId(currentUser.getId());
        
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