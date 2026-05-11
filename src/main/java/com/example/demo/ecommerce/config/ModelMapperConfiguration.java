package com.example.demo.ecommerce.config;

import com.example.demo.ecommerce.cart.dto.request.CartCreateRequest;
import com.example.demo.ecommerce.cart.repository.Cart;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfiguration {

	@Bean
	public ModelMapper modelMapper() {
		var modelMapper = new ModelMapper();
		modelMapper.createTypeMap(CartCreateRequest.class, Cart.class)
				.addMapping(CartCreateRequest::isSpecial, Cart::setSpecial);
		return modelMapper;
	}
}
