package com.example.bulk_data_management.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bulkDataManagementOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Bulk Data Management API")
                        .description(
                                "REST APIs for employee management, " +
                                        "bulk insert, bulk update, bulk delete " +
                                        "and employee retrieval."
                        )
                        .version("1.0.0"));
    }
}