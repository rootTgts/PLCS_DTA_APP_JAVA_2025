package com.wissen.dta.exception;

import java.util.HashMap;
import java.util.Map;

import org.apache.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalException {
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.put(error.getField(), error.getDefaultMessage());
		}
		return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST).body(errors);
	}

	 @ExceptionHandler(CustomExceptions.class)
	    public ResponseEntity<Map<String, String>> handleCustomException(CustomExceptions ex) {
	        Map<String, String> errorResponse = new HashMap<>();
	        errorResponse.put("error", "Internal Error");
	        errorResponse.put("message", ex.getMessage());
	        return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).body(errorResponse);
	    }

}
