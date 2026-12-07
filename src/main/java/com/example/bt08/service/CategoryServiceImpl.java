package com.example.bt08.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.example.bt08.entity.Category;
import com.example.bt08.exception.CategoryConflictException;
import com.example.bt08.exception.CategoryNotFoundException;
import com.example.bt08.repository.CategoryRepository;
import com.example.bt08.repository.ProductRepository;

@Service
public class CategoryServiceImpl implements ICategoryService {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;
	private final IStorageService storageService;

	public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository,
			IStorageService storageService) {
		this.categoryRepository = categoryRepository;
		this.productRepository = productRepository;
		this.storageService = storageService;
	}

	@Override
	public Category save(Category entity) {
		validateCategoryName(entity.getCategoryName());
		ensureNameAvailable(entity.getCategoryName(), entity.getCategoryId());
		return categoryRepository.save(entity);
	}

	@Override
	public Optional<Category> findById(Long id) {
		return categoryRepository.findById(id);
	}

	@Override
	public List<Category> findAll() {
		return categoryRepository.findAll();
	}

	@Override
	public Page<Category> findAll(Pageable pageable) {
		return categoryRepository.findAll(pageable);
	}

	@Override
	public List<Category> findAll(Sort sort) {
		return categoryRepository.findAll(sort);
	}

	@Override
	public List<Category> findAllById(Iterable<Long> ids) {
		return categoryRepository.findAllById(ids);
	}

	@Override
	public Category findByCategoryName(String name) {
		return categoryRepository.findByCategoryName(name);
	}

	@Override
	public List<Category> findByCategoryNameContaining(String name) {
		return categoryRepository.findByCategoryNameContaining(name);
	}

	@Override
	public Page<Category> findByCategoryNameContaining(String name, Pageable pageable) {
		return categoryRepository.findByCategoryNameContaining(name, pageable);
	}

	@Override
	public Optional<Category> findOne(Example<Category> example) {
		return categoryRepository.findOne(example);
	}

	@Override
	public long count() {
		return categoryRepository.count();
	}

	@Override
	public void delete(Category entity) {
		deleteById(entity.getCategoryId());
	}

	@Override
	public void deleteById(Long id) {
		Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
		if (productRepository.existsByCategory_CategoryId(id)) {
			throw new CategoryConflictException("Không thể xóa Category đang có Product.");
		}
		categoryRepository.delete(category);
		storageService.delete(category.getIcon());
	}

	@Override
	public Category addCategory(String categoryName, MultipartFile icon) {
		String normalizedName = validateCategoryName(categoryName);
		ensureNameAvailable(normalizedName, null);
		Category category = new Category();
		category.setCategoryName(normalizedName);
		if (icon != null && !icon.isEmpty()) {
			String filename = storageService.store(icon);
			category.setIcon(filename);
			try {
				return categoryRepository.save(category);
			} catch (RuntimeException exception) {
				storageService.delete(filename);
				throw exception;
			}
		}
		return categoryRepository.save(category);
	}

	@Override
	public Category updateCategory(Long id, String categoryName, MultipartFile icon) {
		Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
		String normalizedName = validateCategoryName(categoryName);
		ensureNameAvailable(normalizedName, id);

		String oldIcon = category.getIcon();
		String newIcon = null;
		if (icon != null && !icon.isEmpty()) {
			newIcon = storageService.store(icon);
			category.setIcon(newIcon);
		}
		category.setCategoryName(normalizedName);
		Category updated;
		try {
			updated = categoryRepository.save(category);
		} catch (RuntimeException exception) {
			if (newIcon != null) {
				storageService.delete(newIcon);
			}
			throw exception;
		}
		if (newIcon != null && StringUtils.hasText(oldIcon)) {
			storageService.delete(oldIcon);
		}
		return updated;
	}

	private String validateCategoryName(String categoryName) {
		if (!StringUtils.hasText(categoryName)) {
			throw new IllegalArgumentException("Tên Category không được để trống.");
		}
		String name = categoryName.trim();
		if (name.length() > 255) {
			throw new IllegalArgumentException("Tên Category không được vượt quá 255 ký tự.");
		}
		return name;
	}

	private void ensureNameAvailable(String name, Long currentId) {
		Category existing = categoryRepository.findByCategoryName(name);
		if (existing != null && !existing.getCategoryId().equals(currentId)) {
			throw new IllegalArgumentException("Tên Category đã tồn tại.");
		}
	}
}
