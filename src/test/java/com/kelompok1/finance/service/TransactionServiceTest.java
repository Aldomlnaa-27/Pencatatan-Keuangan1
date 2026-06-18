package com.kelompok1.finance.service;

import com.kelompok1.finance.dto.DashboardSummaryDTO;
import com.kelompok1.finance.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void testGetDashboardSummary_MatematikaBenar() {
        Long dummyUserId = 2L; 
        
        when(transactionRepository.sumIncomeByUserId(dummyUserId))
                .thenReturn(new BigDecimal("100000"));
        when(transactionRepository.sumExpenseByUserId(dummyUserId))
                .thenReturn(new BigDecimal("25000"));
        DashboardSummaryDTO result = transactionService.getDashboardSummary(dummyUserId);

        assertEquals(new BigDecimal("100000"), result.getTotalIncome(), "Pemasukan harus 100rb");
        assertEquals(new BigDecimal("25000"), result.getTotalExpense(), "Pengeluaran harus 25rb");
        assertEquals(new BigDecimal("75000"), result.getCurrentBalance(), "Saldo harus 75rb"); 
    }
}