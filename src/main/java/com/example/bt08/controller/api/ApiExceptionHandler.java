package com.example.bt08.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.example.bt08.exception.CategoryConflictException;
import com.example.bt08.exception.CategoryNotFoundException;
import com.example.bt08.exception.StorageException;
import com.example.bt08.model.Response;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(CategoryNotFoundException.class)
	public ResponseEntity<Response> handleNotFound(CategoryNotFoundException exception) {
		return response(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler({CategoryConflictException.class})
	public ResponseEntity<Response> handleConflict(RuntimeException exception) {
		return response(HttpStatus.CONFLICT, exception.getMessage());
	}

	@ExceptionHandler({
			IllegalArgumentException.class,
			MissingServletRequestParameterException.class,
			MissingServletRequestPartException.class,
			MethodArgumentTypeMismatchException.class
	})
	public ResponseEntity<Response> handleBadRequest(Exception exception) {
		String message = exception.getMessage() == null ? "Dữ liệu yêu cầu không hợp lệ." : exception.getMessage();
		return response(HttpStatus.BAD_REQUEST, message);
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<Response> handleUploadTooLarge(MaxUploadSizeExceededException exception) {
		return response(HttpStatus.CONTENT_TOO_LARGE, "Dung lượng upload tối đa là 5MB.");
	}

	@ExceptionHandler(StorageException.class)
	public ResponseEntity<Response> handleStorageFailure(StorageException exception) {
		return response(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
	}

	private ResponseEntity<Response> response(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(new Response(false, message, null));
	}
}
