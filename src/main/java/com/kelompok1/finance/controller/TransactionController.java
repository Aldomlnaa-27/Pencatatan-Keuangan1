package com.kelompok1.finance.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public ResponseEntity<Map<String, Object>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        // 1. Ambil data user yang sedang login
        User currentUser = getAuthenticatedUser();
        
        // 2. Buat instruksi Paginasi (Minta halaman ke-X, ukuran Y, urutkan dari yang terbaru)
        Pageable paging = PageRequest.of(page, size, Sort.by("transactionDate").descending());
        
        // 3. Tarik data dari Service menggunakan instruksi Paginasi tadi
        Page<Transaction> pageTuts = transactionService.getTransactionsByUserId(currentUser.getId(), paging);
        
        // 4. Ubah format dari Entity database ke DTO Frontend
        List<TransactionResponseDTO> responseDTOs = pageTuts.getContent().stream().map(tx -> {
            TransactionResponseDTO dto = new TransactionResponseDTO();
            dto.setId(tx.getId());
            dto.setCategoryName(tx.getCategory().getName());
            dto.setCategoryType(tx.getCategory().getType());
            dto.setAmount(tx.getAmount());
            dto.setDescription(tx.getDescription());
            dto.setTransactionDate(tx.getTransactionDate());
            return dto;
        }).collect(Collectors.toList());

        // 5. Bungkus data beserta metadata halamannya ke dalam Map
        Map<String, Object> response = new HashMap<>();
        response.put("transactions", responseDTOs);
        response.put("currentPage", pageTuts.getNumber());
        response.put("totalItems", pageTuts.getTotalElements());
        response.put("totalPages", pageTuts.getTotalPages());

        return ResponseEntity.ok(response);
    }
}