package com.example.demo.restaurant.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO para respuestas de error detalladas
 * 
 * Esta clase es CRITICA para el manejo de errores en la API ya que proporciona
 * informacion detallada y estructurada de errores. Facilita el debugging
 * y mejora la experiencia del desarrollador en el frontend.
 * 
 * Caracteristicas principales:
 * - Informacion detallada de errores (tipo, mensaje, codigo)
 * - Detalles de validacion de campos (FieldError)
 * - Informacion de contexto (path, timestamp, status)
 * - Soporte para errores de validacion Bean Validation
 * - Metadatos adicionales (details)
 * - Metodos estaticos para crear respuestas comunes
 * - Exclusion de campos nulos en JSON
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    // Tipo de error (ej: "ValidationException", "EntityNotFoundException")
    private String error;
    
    // Mensaje descriptivo del error
    private String message;
    
    // Ruta del endpoint donde ocurrio el error
    private String path;
    
    // Codigo de estado HTTP
    private int status;
    
    // Timestamp de cuando ocurrio el error
    private LocalDateTime timestamp;
    
    // Codigo de error personalizado para identificacion
    private String errorCode;
    
    // Lista de errores de validacion de campos
    private List<FieldError> fieldErrors;
    
    // Detalles adicionales del error (mapa de propiedades)
    private Map<String, Object> details;
    
    /**
     * Clase interna para representar errores de validacion de campos
     * Utilizada para errores de Bean Validation
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        // Nombre del campo que tiene el error
        private String field;
        
        // Valor que fue rechazado
        private Object rejectedValue;
        
        // Mensaje de error del campo
        private String message;
        
        // Codigo de error de validacion
        private String code;
    }
    
    // ==================== METODOS ESTATICOS ====================
    
    /**
     * Crea una respuesta de error simple
     * 
     * @param error Tipo de error
     * @param message Mensaje descriptivo
     * @param status Codigo de estado HTTP
     * @param path Ruta del endpoint
     * @return ErrorResponse con informacion basica
     */
    public static ErrorResponse of(String error, String message, int status, String path) {
        return ErrorResponse.builder()
                .error(error)
                .message(message)
                .status(status)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Crea una respuesta de error con codigo personalizado
     * 
     * @param error Tipo de error
     * @param message Mensaje descriptivo
     * @param status Codigo de estado HTTP
     * @param path Ruta del endpoint
     * @param errorCode Codigo de error personalizado
     * @return ErrorResponse con codigo de error
     */
    public static ErrorResponse of(String error, String message, int status, String path, String errorCode) {
        return ErrorResponse.builder()
                .error(error)
                .message(message)
                .status(status)
                .path(path)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Crea una respuesta de error con detalles de validacion
     * 
     * @param error Tipo de error
     * @param message Mensaje descriptivo
     * @param status Codigo de estado HTTP
     * @param path Ruta del endpoint
     * @param fieldErrors Lista de errores de validacion de campos
     * @return ErrorResponse con errores de validacion
     */
    public static ErrorResponse of(String error, String message, int status, String path, List<FieldError> fieldErrors) {
        return ErrorResponse.builder()
                .error(error)
                .message(message)
                .status(status)
                .path(path)
                .fieldErrors(fieldErrors)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
