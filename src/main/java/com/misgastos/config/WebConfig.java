package com.misgastos.config;

import com.misgastos.web.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/app", "/panel", "/movimientos/**", "/transacciones/**", "/categorias/**", "/presupues/**", "/nuevo-gasto/**")
                .excludePathPatterns("/", "/login", "/registro", "/logout", "/landing/**", "/css/**", "/js/**", "/vendor/**", "/images/**");
    }
}
