package com.techsupply.erp.comun.configuracion;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI techSupplyOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("TechSupply ERP API")
                .version("v1")
                .description("API modular del sistema ERP de TechSupply"));
    }
}
