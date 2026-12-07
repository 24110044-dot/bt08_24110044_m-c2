package com.example.bt08.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.example.bt08.entity.Category;
import com.example.bt08.exception.CategoryConflictException;
import com.example.bt08.repository.CategoryRepository;
import com.example.bt08.repository.ProductRepository;
import org.springframework.web.multipart.MultipartFile;

class CategoryServiceImplTest {

	@Test
	void updateWithoutIconPreservesExistingIcon() {
		Category category = new Category();
		category.setCategoryId(4L);
		category.setCategoryName("Old name");
		category.setIcon("existing.png");
		CategoryRepository categories = org.mockito.Mockito.mock(CategoryRepository.class);
		ProductRepository products = org.mockito.Mockito.mock(ProductRepository.class);
		IStorageService storage = org.mockito.Mockito.mock(IStorageService.class);
		when(categories.findById(4L)).thenReturn(Optional.of(category));
		when(categories.findByCategoryName("New name")).thenReturn(null);
		when(categories.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));
		CategoryServiceImpl service = new CategoryServiceImpl(categories, products, storage);

		Category updated = service.updateCategory(4L, "New name", null);

		assertEquals("existing.png", updated.getIcon());
		verify(storage, never()).store(any(MultipartFile.class));
		verify(storage, never()).delete(any(String.class));
	}

	@Test
	void refusesToDeleteCategoryThatStillHasProducts() {
		Category category = new Category();
		category.setCategoryId(4L);
		CategoryRepository categories = org.mockito.Mockito.mock(CategoryRepository.class);
		ProductRepository products = org.mockito.Mockito.mock(ProductRepository.class);
		IStorageService storage = org.mockito.Mockito.mock(IStorageService.class);
		when(categories.findById(4L)).thenReturn(Optional.of(category));
		when(products.existsByCategory_CategoryId(4L)).thenReturn(true);
		CategoryServiceImpl service = new CategoryServiceImpl(categories, products, storage);

		assertThrows(CategoryConflictException.class, () -> service.deleteById(4L));
		verify(categories, never()).delete(any(Category.class));
		verify(storage, never()).delete(any(String.class));
	}
}
