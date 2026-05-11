package com.example.demo.ecommerce.exception.handler;

import com.example.demo.ecommerce.exception.ApiError;
import com.example.demo.ecommerce.exception.ApiSubError;
import com.example.demo.ecommerce.exception.exceptions.BusinessRuleException;
import com.example.demo.ecommerce.exception.exceptions.NotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(NotFoundException.class)
	protected ResponseEntity<Object> handleNotFound(NotFoundException ex, WebRequest request) {
		var body = new ApiError(NOT_FOUND, ex.getMessage());
		return ResponseEntity.status(body.getStatus()).body(body);
	}

	@ExceptionHandler(BusinessRuleException.class)
	protected ResponseEntity<Object> handleBusinessRule(BusinessRuleException ex, WebRequest request) {
		var body = new ApiError(BAD_REQUEST, ex.getMessage());
		return ResponseEntity.status(body.getStatus()).body(body);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	protected ResponseEntity<Object> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
		var detail = "Parámetro inválido: " + ex.getName();
		if (ex.getValue() != null) {
			detail += " (valor recibido: " + ex.getValue() + ")";
		}
		var body = new ApiError(BAD_REQUEST, detail);
		return ResponseEntity.status(body.getStatus()).body(body);
	}

	@Override
	@NonNull
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			@NonNull MethodArgumentNotValidException ex,
			@NonNull HttpHeaders headers,
			@NonNull HttpStatusCode status,
			@NonNull WebRequest request) {
		var subErrors = ex.getBindingResult().getFieldErrors().stream()
				.map(fe -> ApiSubError.builder()
						.field(fe.getField())
						.message(fe.getDefaultMessage())
						.build())
				.toList();
		var body = ApiError.builder()
				.status(HttpStatus.BAD_REQUEST)
				.message("Error de validación")
				.subErrors(subErrors)
				.build();
		return handleExceptionInternal(ex, body, headers, body.getStatus(), request);
	}
}
