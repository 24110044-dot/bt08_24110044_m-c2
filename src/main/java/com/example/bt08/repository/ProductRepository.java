package com.example.bt08.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bt08.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByProductNameContaining(String name);

	Page<Product> findByProductNameContaining(String name, Pageable pageable);

	Product findByProductName(String name);

	List<Product> findByCreateDate(Date createAt);

	boolean existsByCategory_CategoryId(Long categoryId);
}
