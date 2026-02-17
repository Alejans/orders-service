package com.ecommerce.orders.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Bean
	public ApiVersionRequestMappingHandlerMapping apiVersionRequestMappingHandlerMapping() {
		return new ApiVersionRequestMappingHandlerMapping("api/v");
	}
}