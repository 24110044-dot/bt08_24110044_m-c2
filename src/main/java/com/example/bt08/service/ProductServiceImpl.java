package com.example.bt08.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bt08.entity.Category;
import com.example.bt08.entity.Product;
import com.example.bt08.exception.CategoryNotFoundException;
import com.example.bt08.exception.ProductNotFoundException;
import com.example.bt08.model.ProductRequest;
import com.example.bt08.repository.CategoryRepository;
import com.example.bt08.repository.ProductRepository;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements IProductService {

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;

	public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
	}

	@Override
	public List<Product> findAll() {
		return productRepository.findAll();
	}

	@Override
	public Product findById(Long id) {
		return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	@Override
	@Transactional
	public Product create(ProductRequest request) {
		Category category = findCategory(request.getCategoryId());
		Product product = new Product();
		applyRequest(product, request, category);
		product.setCreateDate(new Date());
		return productRepository.save(product);
	}

	@Override
	@Transactional
	public Product update(Long id, ProductRequest request) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException(id));
		Category category = findCategory(request.getCategoryId());
		applyRequest(product, request, category);
		return productRepository.save(product);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException(id));
		productRepository.delete(product);
	}

	private Category findCategory(Long categoryId) {
		return categoryRepository.findById(categoryId)
				.orElseThrow(() -> new CategoryNotFoundException(categoryId));
	}

	private void applyRequest(Product product, ProductRequest request, Category category) {
		product.setProductName(request.getProductName().trim());
		product.setQuantity(request.getQuantity());
		product.setUnitPrice(request.getUnitPrice());
		product.setImages(request.getImages());
		product.setDescription(request.getDescription());
		product.setDiscount(request.getDiscount());
		product.setStatus(request.getStatus());
		product.setCategory(category);
	}
}
