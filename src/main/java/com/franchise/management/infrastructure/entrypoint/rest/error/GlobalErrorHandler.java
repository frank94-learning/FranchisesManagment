package com.franchise.management.infrastructure.entrypoint.rest.error;

import com.franchise.management.domain.exception.BusinessRuleException;
import com.franchise.management.domain.exception.DuplicateResourceException;
import com.franchise.management.domain.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalErrorHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public Mono<ResponseEntity<ErrorResponse>> handleNotFound(ResourceNotFoundException ex, ServerHttpRequest request) {
		return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
	}

	@ExceptionHandler(DuplicateResourceException.class)
	public Mono<ResponseEntity<ErrorResponse>> handleDuplicate(DuplicateResourceException ex, ServerHttpRequest request) {
		return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request);
	}

	@ExceptionHandler(BusinessRuleException.class)
	public Mono<ResponseEntity<ErrorResponse>> handleBusinessRule(BusinessRuleException ex, ServerHttpRequest request) {
		return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
	}

	@ExceptionHandler(WebExchangeBindException.class)
	public Mono<ResponseEntity<ErrorResponse>> handleValidation(WebExchangeBindException ex, ServerHttpRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
			errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
		}
		ErrorResponse body = ErrorResponse.validation(
				"Request validation failed",
				request.getPath().value(),
				errors
		);
		return Mono.just(ResponseEntity.badRequest().body(body));
	}

	@ExceptionHandler(ServerWebInputException.class)
	public Mono<ResponseEntity<ErrorResponse>> handleInvalidInput(ServerWebInputException ex, ServerHttpRequest request) {
		String reason = ex.getReason() != null ? ex.getReason() : "Invalid request input";
		return buildResponse(HttpStatus.BAD_REQUEST, reason, request);
	}

	private Mono<ResponseEntity<ErrorResponse>> buildResponse(HttpStatus status, String message, ServerHttpRequest request) {
		ErrorResponse body = ErrorResponse.of(status.value(), status.getReasonPhrase(), message, request.getPath().value());
		return Mono.just(ResponseEntity.status(status).body(body));
	}
}
