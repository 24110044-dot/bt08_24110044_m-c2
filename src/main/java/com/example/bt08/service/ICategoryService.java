package com.example.bt08.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.multipart.MultipartFile;

import com.example.bt08.entity.Category;

public interface ICategoryService {

	Category save(Category entity);

	Optional<Category> findById(Long id);

	List<Category> findAll();

	Page<Category> findAll(Pageable pageable);

	List<Category> findAll(Sort sort);

	List<Category> findAllById(Iterable<Long> ids);

	Category findByCategoryName(String name);

	List<Category> findByCategoryNameContaining(String name);

	Page<Category> findByCategoryNameContaining(String name, Pageable pageable);

	Optional<Category> findOne(Example<Category> example);

	long count();

	void delete(Category entity);

	void deleteById(Long id);

	Category addCategory(String categoryName, MultipartFile icon);

	Category updateCategory(Long id, String categoryName, MultipartFile icon);
}
