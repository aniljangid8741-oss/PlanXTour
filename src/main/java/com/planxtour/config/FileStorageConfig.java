package com.planxtour.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig implements WebMvcConfigurer {

    @Value("${planxtour.upload.profile-dir:./uploads/profiles}")
    private String profileDir;

    /**
     * Only guide profile photos are publicly served.
     * Identity documents live in upload.identity-dir and are NEVER mapped as public static resources.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path path = Paths.get(profileDir).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/profiles/**")
                .addResourceLocations("file:" + path.toString() + "/");
    }
}
