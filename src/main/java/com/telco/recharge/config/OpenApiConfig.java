package com.telco.recharge.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadatos basicos del documento OpenAPI que consume Scalar. */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    OpenAPI telcoOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Telco Recharge Simulator API")
                .description("API de recargas y simulacion de consumo prepago")
                .version("1.0.0"));
    }
}
