package com.kelompok1.finance.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.kelompok1.finance.entity.Category;
public interface CategoryRepository extends JpaRepository<Category, Long>{
       
}
