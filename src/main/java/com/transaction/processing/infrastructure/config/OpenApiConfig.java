package com.transaction.processing.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class OpenApiConfig {

    @Bean
    public OpenAPI transactionProcessingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Transaction Processing API")
                        .description("API documentation for transaction processing service")
                        .version("v1"));
    }

    @Bean
    public GroupedOpenApi transactionsApi() {
        return GroupedOpenApi.builder()
                .group("transactions")
                .pathsToMatch("/transactions/**")
                .build();
    }
}
