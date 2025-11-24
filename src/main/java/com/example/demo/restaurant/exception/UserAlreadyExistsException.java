package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando se intenta crear un usuario que ya existe
 * 
 * Esta clase es CRITICA para el manejo de errores de usuarios ya que
 * proporciona una excepcion especifica para casos donde se intenta
 * crear un usuario con datos que ya existen en el sistema. Permite
 * un manejo granular de errores y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para usuarios duplicados
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta crear un usuario con email o username duplicado
 */
public class UserAlreadyExistsException extends RestaurantException {
    
    // Codigo de error especifico para usuarios duplicados
    private static final String ERROR_CODE = "USER_ALREADY_EXISTS";
    
    /**
     * Constructor con email duplicado
     * 
     * @param email Email duplicado
     */
    public UserAlreadyExistsException(String email) {
        super(String.format("El email ya esta registrado: %s", email), ERROR_CODE, email);
    }
    
    /**
     * Constructor con username duplicado
     * 
     * @param username Username duplicado
     */
    public UserAlreadyExistsException(String username, boolean isUsername) {
        super(String.format("El nombre de usuario ya existe: %s", username), ERROR_CODE, username);
    }
    
    /**
     * Constructor con telefono duplicado
     * 
     * @param phoneNumber Telefono duplicado
     */
    public UserAlreadyExistsException(String phoneNumber, String field) {
        super(String.format("El %s ya esta registrado: %s", field, phoneNumber), ERROR_CODE, phoneNumber);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public UserAlreadyExistsException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
