package com.example.demo.ecommerce.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

	@Bean
	public OpenAPI swaggerApiInfo() {
		var info = new Info()
				.title("eCommerce — Swagger")
				.version("1.0")
				.description("Documentación interactiva (Swagger UI). Compras por DNI y carrito.");
		return new OpenAPI().info(info);
	}
}
