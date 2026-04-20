package com.wqm.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Water Quality Monitor API",
                version = "v1",
                description = "API for monitoring water quality metrics",
                contact = @Contact(name = "WQM")
        )
)
public class OpenApiConfig {
}
