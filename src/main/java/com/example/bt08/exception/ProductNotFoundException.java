package com.example.bt08.exception;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException(Long id) {
		super("Không tìm thấy Product với ID: " + id);
	}
}
