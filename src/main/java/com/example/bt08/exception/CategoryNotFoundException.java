package com.example.bt08.exception;

public class CategoryNotFoundException extends RuntimeException {

	public CategoryNotFoundException(Long id) {
		super("Không tìm thấy Category với ID: " + id);
	}
}
