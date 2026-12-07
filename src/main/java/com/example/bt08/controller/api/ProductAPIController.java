package com.example.bt08.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt08.entity.Product;
import com.example.bt08.model.ProductRequest;
import com.example.bt08.model.Response;
import com.example.bt08.service.IProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/product")
@Validated
@Tag(name = "Product", description = "CRUD API quản lý Product")
public class ProductAPIController {

	private static final String SUCCESS = "Thành công";
	private final IProductService productService;

	public ProductAPIController(IProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	@Operation(summary = "Lấy danh sách Product")
	public ResponseEntity<Response> getAllProducts() {
		List<Product> products = productService.findAll();
		return ResponseEntity.ok(new Response(true, SUCCESS, products));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Lấy Product theo ID")
	public ResponseEntity<Response> getProduct(@PathVariable Long id) {
		return ResponseEntity.ok(new Response(true, SUCCESS, productService.findById(id)));
	}

	@PostMapping
	@Operation(summary = "Thêm Product")
	public ResponseEntity<Response> createProduct(@Valid @RequestBody ProductRequest request) {
		Product created = productService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(new Response(true, SUCCESS, created));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Cập nhật Product")
	public ResponseEntity<Response> updateProduct(
			@PathVariable Long id,
			@Valid @RequestBody ProductRequest request) {
		Product updated = productService.update(id, request);
		return ResponseEntity.ok(new Response(true, SUCCESS, updated));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Xóa Product")
	public ResponseEntity<Response> deleteProduct(@PathVariable Long id) {
		productService.deleteById(id);
		return ResponseEntity.ok(new Response(true, SUCCESS, null));
	}
}
