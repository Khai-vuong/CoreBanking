package com.corebanking.actuator;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ActuatorOpenApiConfig {

    @Bean
    GlobalOpenApiCustomizer actuatorSecurityCustomizer() {
        return this::_addBearerSecurityToProtectedActuatorOperations;
    }

    private void _addBearerSecurityToProtectedActuatorOperations(OpenAPI openAPI) {
        if (openAPI.getPaths() == null) {
            return;
        }

        openAPI.getPaths().forEach((path, pathItem) -> {
            boolean actuatorPath = "/actuator".equals(path)
                    || path.startsWith("/actuator/");
            boolean publicHealthPath = "/actuator/health".equals(path);

            if (actuatorPath && !publicHealthPath) {
                pathItem.readOperations().forEach(operation -> operation.addSecurityItem(
                        new SecurityRequirement().addList("bearerAuth")));
            }
        });
    }
}
