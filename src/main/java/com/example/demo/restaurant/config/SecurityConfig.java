package com.example.demo.restaurant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de Spring Security para la aplicación
 * 
 * Esta configuración es TEMPORAL y básica para permitir que la aplicación
 * inicie correctamente. Posteriormente se implementará JWT y autenticación
 * completa con roles y permisos específicos.
 * 
 * Características actuales:
 * - PasswordEncoder para encriptar contraseñas
 * - Configuración básica de seguridad web
 * - Permite acceso a todos los endpoints (temporal)
 * - Configuración para desarrollo local
 * 
 * TODO: Implementar JWT, roles, permisos y autenticación completa
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Configura el PasswordEncoder para encriptar contraseñas
     * 
     * BCrypt es un algoritmo de hash seguro y ampliamente utilizado
     * que incluye salt automático y es resistente a ataques de fuerza bruta
     * 
     * @return PasswordEncoder configurado con BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configura la cadena de filtros de seguridad
     * 
     * Configuración TEMPORAL que permite acceso a todos los endpoints
     * para desarrollo y testing. En producción se implementará
     * autenticación JWT y autorización por roles
     * 
     * @param http HttpSecurity para configurar
     * @return SecurityFilterChain configurado
     * @throws Exception si hay error en la configuración
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Desactiva CSRF para desarrollo (temporal)
            .csrf(csrf -> csrf.disable())
            
            // Configura autorización de endpoints
            .authorizeHttpRequests(authz -> authz
                // Permite acceso a todos los endpoints (temporal)
                .anyRequest().permitAll()
            )
            
            // Desactiva autenticación básica (temporal)
            .httpBasic(basic -> basic.disable())
            
            // Desactiva autenticación de formularios (temporal)
            .formLogin(form -> form.disable());

        return http.build();
    }
}

