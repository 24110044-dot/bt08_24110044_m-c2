package com.example.bt08.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.bt08.entity.Category;
import com.example.bt08.exception.CategoryNotFoundException;
import com.example.bt08.model.Response;
import com.example.bt08.service.ICategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/category")
@Tag(name = "Category", description = "CRUD API quản lý Category")
public class CategoryAPIController {

	private static final String SUCCESS = "Thành công";
	private final ICategoryService categoryService;

	public CategoryAPIController(ICategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@GetMapping
	@Operation(summary = "Lấy tất cả Category", description = "Trả về danh sách Category.")
	public ResponseEntity<Response> getAllCategories() {
		List<Category> categories = categoryService.findAll();
		return ResponseEntity.ok(new Response(true, SUCCESS, categories));
	}

	@PostMapping("/getCategory")
	@Operation(summary = "Lấy Category theo ID")
	public ResponseEntity<Response> getCategory(
			@Parameter(description = "ID của Category", required = true)
			@RequestParam Long id) {
		Category category = categoryService.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
		return ResponseEntity.ok(new Response(true, SUCCESS, category));
	}

	@PostMapping(value = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "Thêm Category", description = "Tạo Category mới, icon là file ảnh tùy chọn.")
	public ResponseEntity<Response> addCategory(
			@Parameter(description = "Tên Category", required = true)
			@RequestParam String categoryName,
			@Parameter(description = "Ảnh icon (JPG, JPEG, PNG, GIF hoặc BMP)")
			@RequestParam(required = false) MultipartFile icon) {
		Category created = categoryService.addCategory(categoryName, icon);
		return ResponseEntity.status(HttpStatus.CREATED).body(new Response(true, SUCCESS, created));
	}

	@PutMapping(value = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "Cập nhật Category", description = "Không gửi icon mới sẽ giữ nguyên icon hiện tại.")
	public ResponseEntity<Response> updateCategory(
			@Parameter(description = "ID của Category", required = true)
			@RequestParam Long categoryId,
			@Parameter(description = "Tên Category", required = true)
			@RequestParam String categoryName,
			@Parameter(description = "Ảnh icon mới (tùy chọn)")
			@RequestParam(required = false) MultipartFile icon) {
		Category updated = categoryService.updateCategory(categoryId, categoryName, icon);
		return ResponseEntity.ok(new Response(true, SUCCESS, updated));
	}

	@DeleteMapping("/deleteCategory")
	@Operation(summary = "Xóa Category", description = "Không cho xóa Category còn Product liên kết.")
	public ResponseEntity<Response> deleteCategory(
			@Parameter(description = "ID của Category", required = true)
			@RequestParam Long categoryId) {
		categoryService.deleteById(categoryId);
		return ResponseEntity.ok(new Response(true, SUCCESS, null));
	}
}
