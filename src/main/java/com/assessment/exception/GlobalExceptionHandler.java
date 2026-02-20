package com.assessment.exception;

import com.assessment.dto.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.NOT_FOUND.value())
				.error("Not Found")
				.path(request.getDescription(false).replace("uri=", ""))
				.message(ex.getMessage())
				.build();
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
		List<ApiError.FieldErrorDto> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> new ApiError.FieldErrorDto(e.getField(), e.getDefaultMessage()))
				.collect(Collectors.toList());
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.BAD_REQUEST.value())
				.error("Validation Failed")
				.path(request.getDescription(false).replace("uri=", ""))
				.message("Invalid request")
				.fieldErrors(fieldErrors)
				.build();
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler({BadCredentialsException.class, InvalidCredentialsException.class})
	public ResponseEntity<ApiError> handleUnauthorized(Exception ex, WebRequest request) {
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.UNAUTHORIZED.value())
				.error("Unauthorized")
				.path(request.getDescription(false).replace("uri=", ""))
				.message(ex.getMessage() != null ? ex.getMessage() : "Invalid credentials")
				.build();
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.FORBIDDEN.value())
				.error("Forbidden")
				.path(request.getDescription(false).replace("uri=", ""))
				.message("Access denied")
				.build();
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ApiError> handleConflict(ConflictException ex, WebRequest request) {
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.CONFLICT.value())
				.error("Conflict")
				.path(request.getDescription(false).replace("uri=", ""))
				.message(ex.getMessage())
				.build();
		return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException ex, WebRequest request) {
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.NOT_FOUND.value())
				.error("Not Found")
				.path(request.getDescription(false).replace("uri=", ""))
				.message("Resource not found")
				.build();
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.BAD_REQUEST.value())
				.error("Bad Request")
				.path(request.getDescription(false).replace("uri=", ""))
				.message(ex.getMessage() != null ? ex.getMessage() : "Invalid argument")
				.build();
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> handleGeneric(Exception ex, WebRequest request) {
		ApiError body = ApiError.builder()
				.timestamp(Instant.now())
				.status(HttpStatus.INTERNAL_SERVER_ERROR.value())
				.error("Internal Server Error")
				.path(request.getDescription(false).replace("uri=", ""))
				.message("An error occurred")
				.build();
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
	}
}
