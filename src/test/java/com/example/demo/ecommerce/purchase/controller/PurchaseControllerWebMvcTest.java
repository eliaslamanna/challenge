package com.example.demo.ecommerce.purchase.controller;

import com.example.demo.ecommerce.exception.handler.RestExceptionHandler;
import com.example.demo.ecommerce.purchase.service.PurchaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PurchaseControllerWebMvcTest {

	@Mock
	private PurchaseService purchaseService;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		var validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mockMvc = MockMvcBuilders.standaloneSetup(new PurchaseController(purchaseService))
				.setControllerAdvice(new RestExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@Test
	@DisplayName("GET /purchases returns 400 when the required dni query parameter is missing")
	void list_returns_400_when_dni_missing() throws Exception {
		mockMvc.perform(get("/purchases"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Error de validación"));
	}

}
