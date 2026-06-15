package com.kelompok1.finance.config;

import com.kelompok1.finance.entity.Category;
import com.kelompok1.finance.entity.User;
import com.kelompok1.finance.repository.CategoryRepository;
import com.kelompok1.finance.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedDatabase(UserRepository userRepository, CategoryRepository categoryRepository) {
        return args -> {
            // 1. Cek dan Seed Data User
            if (userRepository.count() == 0) {
                User user = new User();
                user.setUsername("latif");
                user.setEmail("latif@unpam.ac.id");
                user.setPassword("rahasia123"); 
                userRepository.save(user);
                System.out.println(" Data Seed: User default (ID 1) berhasil dibuat!");
            }

            // 2. Cek dan Seed Data Kategori
            if (categoryRepository.count() == 0) {
                Category incomeCategory = new Category();
                incomeCategory.setName("Uang Saku");
                incomeCategory.setType("INCOME");

                Category expenseCategory = new Category();
                expenseCategory.setName("Makan & Minum");
                expenseCategory.setType("EXPENSE");

                categoryRepository.save(incomeCategory);
                categoryRepository.save(expenseCategory);
                System.out.println(" Data Seed: Kategori default berhasil dibuat!");
            }
        };
    }
}