package com.parkinggarage.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI parkingGarageOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Parking Garage Manager API")
                        .version("v1")
                        .description("REST API for garage configuration and parking operations."));
    }
}
