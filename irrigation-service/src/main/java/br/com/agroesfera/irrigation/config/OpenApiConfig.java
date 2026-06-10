package br.com.agroesfera.irrigation.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Agroesfera – Sensor Service API")
                        .description("Servico responsavel pela coleta e consulta de leituras dos sensores IoT do sistema Agroesfera.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe Agroesfera – 3ESPS FIAP 2026")
                                .email("agroesfera@fiap.com.br")))
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth",
                                new SecurityScheme()
                                        .name("BearerAuth")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Informe o token JWT obtido em POST /api/v1/auth/login")));
    }
}
