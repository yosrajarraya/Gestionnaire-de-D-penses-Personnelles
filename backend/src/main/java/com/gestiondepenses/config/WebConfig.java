package com.gestiondepenses.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String TOUTES_LES_ROUTES_API = "/api/**";
    private static final String[] ROUTES_PUBLIQUES = {"/api/auth/inscription", "/api/auth/connexion"};
    private static final String[] METHODES_AUTORISEES = {"GET", "POST", "PUT", "DELETE", "OPTIONS"};

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    /** Toutes les routes /api sont protégées, sauf l'inscription et la connexion. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(TOUTES_LES_ROUTES_API)
                .excludePathPatterns(ROUTES_PUBLIQUES);
    }

    /** Autorise le frontend (servi sur un autre port, ex. 5500) à appeler l'API. */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping(TOUTES_LES_ROUTES_API)
                .allowedOrigins("*")
                .allowedMethods(METHODES_AUTORISEES)
                .allowedHeaders("*")
                .exposedHeaders(HttpHeaders.CONTENT_DISPOSITION);
    }
}
