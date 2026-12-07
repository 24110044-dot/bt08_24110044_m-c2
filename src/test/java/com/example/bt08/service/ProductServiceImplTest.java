package com.example.bt08.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.example.bt08.entity.Category;
import com.example.bt08.entity.Product;
import com.example.bt08.exception.CategoryNotFoundException;
import com.example.bt08.model.ProductRequest;
import com.example.bt08.repository.CategoryRepository;
import com.example.bt08.repository.ProductRepository;

class ProductServiceImplTest {

	@Test
	void createUsesExistingCategoryAndSetsCreationDate() {
		Category category = new Category();
		category.setCategoryId(3L);
		CategoryRepository categories = org.mockito.Mockito.mock(CategoryRepository.class);
		ProductRepository products = org.mockito.Mockito.mock(ProductRepository.class);
		when(categories.findById(3L)).thenReturn(Optional.of(category));
		when(products.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
		ProductServiceImpl service = new ProductServiceImpl(products, categories);
		Date beforeCreate = new Date();

		Product created = service.create(validRequest());

		Date afterCreate = new Date();
		assertEquals("Laptop", created.getProductName());
		assertEquals(category, created.getCategory());
		assertNotNull(created.getCreateDate());
		assertTrue(!created.getCreateDate().before(beforeCreate));
		assertTrue(!created.getCreateDate().after(afterCreate));
	}

	@Test
	void createRejectsUnknownCategoryWithoutSavingProduct() {
		CategoryRepository categories = org.mockito.Mockito.mock(CategoryRepository.class);
		ProductRepository products = org.mockito.Mockito.mock(ProductRepository.class);
		when(categories.findById(3L)).thenReturn(Optional.empty());
		ProductServiceImpl service = new ProductServiceImpl(products, categories);

		assertThrows(CategoryNotFoundException.class, () -> service.create(validRequest()));
		verify(products, never()).save(any(Product.class));
	}

	@Test
	void updateKeepsOriginalCreationDate() {
		Category category = new Category();
		category.setCategoryId(3L);
		Date originalDate = new Date(1_700_000_000_000L);
		Product product = new Product();
		product.setProductId(8L);
		product.setCreateDate(originalDate);
		CategoryRepository categories = org.mockito.Mockito.mock(CategoryRepository.class);
		ProductRepository products = org.mockito.Mockito.mock(ProductRepository.class);
		when(products.findById(8L)).thenReturn(Optional.of(product));
		when(categories.findById(3L)).thenReturn(Optional.of(category));
		when(products.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));
		ProductServiceImpl service = new ProductServiceImpl(products, categories);

		Product updated = service.update(8L, validRequest());

		assertEquals(originalDate, updated.getCreateDate());
	}

	private ProductRequest validRequest() {
		ProductRequest request = new ProductRequest();
		request.setProductName("  Laptop  ");
		request.setQuantity(5);
		request.setUnitPrice(1200.0);
		request.setImages("laptop.jpg");
		request.setDescription("Máy tính xách tay");
		request.setDiscount(10.0);
		request.setStatus((short) 1);
		request.setCategoryId(3L);
		return request;
	}
}
