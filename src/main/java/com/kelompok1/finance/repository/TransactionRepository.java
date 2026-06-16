package com.kelompok1.finance.repository;

import com.kelompok1.finance.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    // UBAH BARIS INI: Dari List menjadi Page, dan tambahkan parameter Pageable
    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user.id = :userId AND t.category.type = 'INCOME'")
    BigDecimal sumIncomeByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user.id = :userId AND t.category.type = 'EXPENSE'")
    BigDecimal sumExpenseByUserId(@Param("userId") Long userId);
}