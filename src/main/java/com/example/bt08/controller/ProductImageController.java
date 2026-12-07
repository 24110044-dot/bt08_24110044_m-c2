package com.example.bt08.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt08.service.IStorageService;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/admin/products/images")
@Tag(name = "Product", description = "API quản lý Product và hình ảnh")
public class ProductImageController {

	private final IStorageService storageService;

	public ProductImageController(IStorageService storageService) {
		this.storageService = storageService;
	}

	@GetMapping("/{filename:.+}")
	public ResponseEntity<Resource> getProductImage(@PathVariable String filename) {
		Resource resource = storageService.loadAsResource(filename);
		MediaType mediaType = MediaTypeFactory.getMediaType(resource)
				.filter(type -> "image".equals(type.getType()))
				.orElseThrow(() -> new IllegalArgumentException("File được yêu cầu không phải là ảnh."));
		return ResponseEntity.ok()
				.contentType(mediaType)
				.body(resource);
	}
}
