package com.horizontesculturales.backend.config;

import java.nio.file.Path;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String directorioImagenes;

    public WebConfig(@Value("${almacenamiento.directorio}") String directorioImagenes) {
        this.directorioImagenes = directorioImagenes;
    }

    // Todos los controllers pasan a vivir bajo /api, sin tocarlos uno por uno.
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", HandlerTypePredicate.forAnnotation(RestController.class));
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // El panel de administracion vive en la carpeta admin/ del repositorio.
        registry.addResourceHandler("/admin/**").addResourceLocations("file:../admin/");

        // Las imagenes subidas se sirven desde la carpeta configurada.
        String carpeta = Path.of(directorioImagenes).toAbsolutePath().normalize().toUri().toString();
        if (!carpeta.endsWith("/")) {
            carpeta += "/";
        }
        registry.addResourceHandler("/uploads/**")
            .addResourceLocations(carpeta)
            .setCacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic());
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/admin", "/admin/");
        registry.addViewController("/admin/").setViewName("forward:/admin/index.html");
    }
}