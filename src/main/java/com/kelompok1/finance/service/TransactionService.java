package com.kelompok1.finance.service;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kelompok1.finance.dto.DashboardSummaryDTO;
import com.kelompok1.finance.entity.Transaction;
import com.kelompok1.finance.repository.TransactionRepository;


@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    //   import org.springframework.data.domain.Page dan Pageable;
    public Page<Transaction> getTransactionsByUserId(Long userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable);
    }

    // Menambah transaksi baru dengan Anotasi @Transactional (ACID)
    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        // Contoh Logika Bisnis: Validasi jumlah uang tidak boleh minus atau nol
        if (transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Jumlah transaksi harus lebih besar dari 0");
        }
        
        // Nanti di sini kita juga bisa tambahkan logika untuk mengecek
        // apakah User ID dan Category ID yang dikirim benar-benar ada di database.

        return transactionRepository.save(transaction);
    }

    // Method untuk menghitung Saldo
    public DashboardSummaryDTO getDashboardSummary(Long userId) {
        BigDecimal totalIncome = transactionRepository.sumIncomeByUserId(userId);
        BigDecimal totalExpense = transactionRepository.sumExpenseByUserId(userId);
        BigDecimal currentBalance = totalIncome.subtract(totalExpense);

        DashboardSummaryDTO summary = new DashboardSummaryDTO();
        summary.setTotalIncome(totalIncome);
        summary.setTotalExpense(totalExpense);
        summary.setCurrentBalance(currentBalance);

        return summary;
    }
}