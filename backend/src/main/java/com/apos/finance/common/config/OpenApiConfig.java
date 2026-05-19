package com.apos.finance.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apFinanceOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("APOS Finance API")
                .description("AI-Assisted Personal Finance Operating System — REST API")
                .version("v1")
                .contact(new Contact()
                    .name("APOS Finance")
                    .email("admin@apos.finance"))
                .license(new License()
                    .name("Private")))
            .addServersItem(new Server()
                .url("/api/v1")
                .description("API v1"));
    }
}
