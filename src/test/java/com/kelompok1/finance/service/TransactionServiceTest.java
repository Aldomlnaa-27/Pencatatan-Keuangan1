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

// Stiker ajaib untuk mengaktifkan Mockito (Database Palsu)
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    // 1. Kita buat database palsu (Mock)
    @Mock
    private TransactionRepository transactionRepository;

    // 2. Kita suntikkan database palsu tersebut ke dalam Service yang asli
    @InjectMocks
    private TransactionService transactionService;

    // 3. Stiker bahwa ini adalah fungsi yang harus dites
    @Test
    void testGetDashboardSummary_MatematikaBenar() {
        // A. PERSIAPAN (Arrange)
        Long dummyUserId = 2L; 
        
        // Kita skenariokan seolah-olah database mengirim angka ini:
        // Pemasukan: 100.000, Pengeluaran: 25.000
        when(transactionRepository.sumIncomeByUserId(dummyUserId))
                .thenReturn(new BigDecimal("100000"));
        when(transactionRepository.sumExpenseByUserId(dummyUserId))
                .thenReturn(new BigDecimal("25000"));

        // B. EKSEKUSI (Act)
        // Kita suruh Service menghitung saldonya
        DashboardSummaryDTO result = transactionService.getDashboardSummary(dummyUserId);

        // C. PEMBUKTIAN (Assert)
        // Kita bandingkan ekspektasi kita dengan hasil asli dari Service
        assertEquals(new BigDecimal("100000"), result.getTotalIncome(), "Pemasukan harus 100rb");
        assertEquals(new BigDecimal("25000"), result.getTotalExpense(), "Pengeluaran harus 25rb");
        
        // Matematika puncaknya: 100.000 - 25.000 harusnya 75.000
        assertEquals(new BigDecimal("75000"), result.getCurrentBalance(), "Saldo harus 75rb"); 
    }
}