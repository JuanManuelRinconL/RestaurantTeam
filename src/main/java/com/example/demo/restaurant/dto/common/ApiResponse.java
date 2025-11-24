package com.example.demo.restaurant.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respuestas estandarizadas de la API
 * 
 * Esta clase es CRITICA para la consistencia de la API ya que proporciona
 * un formato estandarizado para todas las respuestas REST. Facilita el
 * manejo de errores en el frontend y mejora la experiencia del desarrollador.
 * 
 * Caracteristicas principales:
 * - Formato consistente para todas las respuestas
 * - Soporte para datos genericos (T)
 * - Indicador de exito/fallo
 * - Mensajes descriptivos y codigos de error
 * - Timestamp automatico
 * - Metodos estaticos para crear respuestas comunes
 * - Exclusion de campos nulos en JSON
 * 
 * @param <T> Tipo de datos que contiene la respuesta
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    // Indica si la operacion fue exitosa
    private boolean success;
    
    // Mensaje descriptivo de la respuesta (para casos exitosos)
    private String message;
    
    // Datos de la respuesta (puede ser cualquier tipo)
    private T data;
    
    // Mensaje de error (para casos de fallo)
    private String error;
    
    // Codigo de error para identificacion especifica
    private String errorCode;
    
    // Timestamp de cuando se genero la respuesta
    private LocalDateTime timestamp;
    
    // ==================== METODOS ESTATICOS PARA RESPUESTAS EXITOSAS ====================
    
    /**
     * Crea una respuesta exitosa con datos
     * 
     * @param data Datos a incluir en la respuesta
     * @return Respuesta exitosa con datos
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Crea una respuesta exitosa con mensaje y datos
     * 
     * @param message Mensaje descriptivo
     * @param data Datos a incluir en la respuesta
     * @return Respuesta exitosa con mensaje y datos
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Crea una respuesta exitosa solo con mensaje
     * 
     * @param message Mensaje descriptivo
     * @return Respuesta exitosa con mensaje
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    // ==================== METODOS ESTATICOS PARA RESPUESTAS DE ERROR ====================
    
    /**
     * Crea una respuesta de error con mensaje
     * 
     * @param error Mensaje de error
     * @return Respuesta de error con mensaje
     */
    public static <T> ApiResponse<T> error(String error) {
        return ApiResponse.<T>builder()
                .success(false)
                .error(error)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Crea una respuesta de error con mensaje y codigo
     * 
     * @param error Mensaje de error
     * @param errorCode Codigo de error para identificacion
     * @return Respuesta de error con mensaje y codigo
     */
    public static <T> ApiResponse<T> error(String error, String errorCode) {
        return ApiResponse.<T>builder()
                .success(false)
                .error(error)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
