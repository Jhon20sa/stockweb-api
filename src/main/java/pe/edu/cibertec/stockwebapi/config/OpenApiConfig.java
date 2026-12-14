package pe.edu.cibertec.stockwebapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Cabecera de Swagger UI y botón "Authorize" para pegar el JWT
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI stockWebOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API StockWeb")
                        .version("1.0.0")
                        .description("Control de inventario y acceso para una tienda de cómputo y accesorios "
                                + "tecnológicos en Lima Metropolitana. Primero llamar a POST /api/auth/login, "
                                + "copiar el token y pegarlo en Authorize."))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
