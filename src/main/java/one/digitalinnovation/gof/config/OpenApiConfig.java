package one.digitalinnovation.gof.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI clienteApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Lab Padrões de Projeto Spring - API")
                        .description("API para gerenciamento de clientes e endereços, com integração ao ViaCEP")
                        .version("v0.0.1")
                        .license(new License()
                                .name("MIT License")
                                .url("https://github.com/ArthurZapater/spring-design-patterns-api/blob/main/LICENSE")));
    }
}
