package com.example.demo.ecommerce.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiError {

	private HttpStatus status;

	private String message;

	@Builder.Default
	private List<ApiSubError> subErrors = List.of();

	public ApiError(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
		this.subErrors = List.of();
	}

}
