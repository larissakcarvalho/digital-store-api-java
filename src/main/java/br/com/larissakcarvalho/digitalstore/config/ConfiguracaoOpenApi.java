package br.com.larissakcarvalho.digitalstore.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentação da API (Swagger/OpenAPI), gerada a partir do próprio código
 * pelo springdoc — o equivalente ao swagger-jsdoc da API em Node, sem
 * comentário mágico: rota nova entra na documentação sozinha.
 *
 * <p>Interface em {@code /swagger-ui.html}, contrato em
 * {@code /v3/api-docs}. O esquema {@code bearerAuth} ensina a interface a
 * pedir o JWT (botão Authorize) e mandar o cabeçalho nas chamadas de teste —
 * sem isso, testar rota de admin pela documentação seria impossível.
 */
@Configuration
public class ConfiguracaoOpenApi {

    @Bean
    public OpenAPI documentacaoDaApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Digital Store API — Java / Spring Boot")
                        .version("0.5.0")
                        .description("A API da Digital Store refeita em Java 21 + Spring Boot 3: "
                                + "catálogo público, CRUD de admin fechado por JWT e "
                                + "cadastro/login de clientes."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token devolvido por POST /auth/login")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
