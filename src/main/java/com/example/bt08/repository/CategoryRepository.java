package com.example.bt08.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bt08.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	List<Category> findByCategoryNameContaining(String name);

	Page<Category> findByCategoryNameContaining(String name, Pageable pageable);

	Category findByCategoryName(String name);
}
