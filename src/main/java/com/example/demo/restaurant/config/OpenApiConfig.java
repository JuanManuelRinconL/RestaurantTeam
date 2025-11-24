package com.example.demo.restaurant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuracion de OpenAPI/Swagger para la documentacion de la API
 * 
 * Esta configuracion es CRITICA para la documentacion de la API ya que
 * define la informacion basica de la API, servidores, y metadatos
 * que aparecen en la interfaz de Swagger UI.
 * 
 * Caracteristicas principales:
 * - Informacion basica de la API (titulo, version, descripcion)
 * - Informacion de contacto del desarrollador
 * - Configuracion de servidores (desarrollo, produccion)
 * - Licencia y terminos de uso
 * - Metadatos para documentacion automatica
 * 
 * Uso: Se utiliza por SpringDoc para generar la documentacion OpenAPI
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configuracion principal de OpenAPI
     * 
     * Define la informacion basica de la API que aparece en Swagger UI
     * incluyendo titulo, version, descripcion, contacto y servidores.
     * 
     * @return Configuracion de OpenAPI
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurant Management API")
                        .version("1.0.0")
                        .description("API REST para la gestion completa de un restaurante. " +
                                "Incluye gestion de usuarios, mesas, menu, pedidos y pagos.")
                        .contact(new Contact()
                                .name("Desarrollador")
                                .email("developer@restaurant.com")
                                .url("https://github.com/restaurant-api"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Servidor de desarrollo local"),
                        new Server()
                                .url("https://api.restaurant.com")
                                .description("Servidor de produccion")
                ));
    }
}
