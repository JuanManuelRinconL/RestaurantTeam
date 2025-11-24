package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando un usuario no es encontrado
 * 
 * Esta clase es CRITICA para el manejo de errores de usuarios ya que
 * proporciona una excepcion especifica para casos donde un usuario
 * no existe en el sistema. Permite un manejo granular de errores
 * y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para usuarios no encontrados
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta acceder a un usuario que no existe
 */
public class UserNotFoundException extends RestaurantException {
    
    // Codigo de error especifico para usuarios no encontrados
    private static final String ERROR_CODE = "USER_NOT_FOUND";
    
    /**
     * Constructor con ID del usuario
     * 
     * @param userId ID del usuario no encontrado
     */
    public UserNotFoundException(Long userId) {
        super(String.format("Usuario no encontrado con ID: %d", userId), ERROR_CODE, userId);
    }
    
    /**
     * Constructor con email del usuario
     * 
     * @param email Email del usuario no encontrado
     */
    public UserNotFoundException(String email) {
        super(String.format("Usuario no encontrado con email: %s", email), ERROR_CODE, email);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public UserNotFoundException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public UserNotFoundException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
