package com.neon.lolCitas.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

	private final AdminInterceptor adminInterceptor;

	public InterceptorConfig(AdminInterceptor adminInterceptor) {
		this.adminInterceptor = adminInterceptor;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(adminInterceptor)
				.addPathPatterns("/api/campeones/**", "/api/productos/**", "/api/usuarios/**", "/api/imagenes/**")
				.excludePathPatterns("/api/usuarios/login", "/api/usuarios/registro");
	}
}
