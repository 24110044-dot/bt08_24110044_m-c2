package com.example.bt08.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.springframework.core.io.UrlResource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.bt08.controller.api.ApiExceptionHandler;
import com.example.bt08.exception.StorageFileNotFoundException;
import com.example.bt08.service.IStorageService;

class ProductImageControllerTest {

	@TempDir
	Path tempDirectory;

	private IStorageService storageService;
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		storageService = Mockito.mock(IStorageService.class);
		mockMvc = MockMvcBuilders.standaloneSetup(new ProductImageController(storageService))
				.setControllerAdvice(new ApiExceptionHandler())
				.build();
	}

	@Test
	void returnsImageWithItsMediaType() throws Exception {
		Path imageFile = Files.createFile(tempDirectory.resolve("product.png"));
		when(storageService.loadAsResource("product.png")).thenReturn(new UrlResource(imageFile.toUri()));

		mockMvc.perform(get("/admin/products/images/product.png"))
				.andExpect(status().isOk())
				.andExpect(content().contentType("image/png"));
	}

	@Test
	void returnsNotFoundWhenImageDoesNotExist() throws Exception {
		when(storageService.loadAsResource("missing.png"))
				.thenThrow(new StorageFileNotFoundException("Không tìm thấy file ảnh."));

		mockMvc.perform(get("/admin/products/images/missing.png"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(false));
	}

	@Test
	void rejectsNonImageFiles() throws Exception {
		Path file = Files.createFile(tempDirectory.resolve("document.txt"));
		when(storageService.loadAsResource("document.txt")).thenReturn(new UrlResource(file.toUri()));

		mockMvc.perform(get("/admin/products/images/document.txt"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(false));
	}
}
