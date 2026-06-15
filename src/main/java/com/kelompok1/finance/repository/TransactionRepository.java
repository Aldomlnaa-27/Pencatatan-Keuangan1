package com.kelompok1.finance.repository;

import com.kelompok1.finance.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    List<Transaction> findByUserId(Long userId);

    // Menghitung total pemasukan (INCOME)
    // COALESCE digunakan agar jika tabel masih kosong, hasilnya 0 (bukan null)
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user.id = :userId AND t.category.type = 'INCOME'")
    BigDecimal sumIncomeByUserId(@Param("userId") Long userId);

    // Menghitung total pengeluaran (EXPENSE)
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user.id = :userId AND t.category.type = 'EXPENSE'")
    BigDecimal sumExpenseByUserId(@Param("userId") Long userId);
}