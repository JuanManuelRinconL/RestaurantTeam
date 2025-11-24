package com.example.demo.restaurant.exception;

/**
 * Excepcion base para el sistema de restaurante
 * 
 * Esta clase es CRITICA para el manejo de errores del restaurante ya que
 * proporciona una excepcion base personalizada para todos los errores
 * del sistema. Permite un manejo consistente y centralizado de errores
 * con informacion detallada para debugging y logging.
 * 
 * Caracteristicas principales:
 * - Excepcion base personalizada para el sistema
 * - Soporte para codigos de error personalizados
 * - Mensajes de error descriptivos
 * - Informacion de contexto para debugging
 * - Integracion con sistema de logging
 * - Manejo consistente de errores
 * 
 * Uso: Se utiliza como clase base para todas las excepciones del sistema
 */
public class RestaurantException extends RuntimeException {
    
    // Codigo de error personalizado para identificacion
    private final String errorCode;
    
    // Informacion adicional del contexto del error
    private final Object context;
    
    /**
     * Constructor con mensaje de error
     * 
     * @param message Mensaje descriptivo del error
     */
    public RestaurantException(String message) {
        super(message);
        this.errorCode = "RESTAURANT_ERROR";
        this.context = null;
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje descriptivo del error
     * @param cause Causa original del error
     */
    public RestaurantException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "RESTAURANT_ERROR";
        this.context = null;
    }
    
    /**
     * Constructor con mensaje y codigo de error
     * 
     * @param message Mensaje descriptivo del error
     * @param errorCode Codigo de error personalizado
     */
    public RestaurantException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.context = null;
    }
    
    /**
     * Constructor con mensaje, codigo de error y causa
     * 
     * @param message Mensaje descriptivo del error
     * @param errorCode Codigo de error personalizado
     * @param cause Causa original del error
     */
    public RestaurantException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = null;
    }
    
    /**
     * Constructor con mensaje, codigo de error y contexto
     * 
     * @param message Mensaje descriptivo del error
     * @param errorCode Codigo de error personalizado
     * @param context Informacion adicional del contexto
     */
    public RestaurantException(String message, String errorCode, Object context) {
        super(message);
        this.errorCode = errorCode;
        this.context = context;
    }
    
    /**
     * Constructor completo con todos los parametros
     * 
     * @param message Mensaje descriptivo del error
     * @param errorCode Codigo de error personalizado
     * @param context Informacion adicional del contexto
     * @param cause Causa original del error
     */
    public RestaurantException(String message, String errorCode, Object context, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = context;
    }
    
    /**
     * Obtiene el codigo de error personalizado
     * 
     * @return Codigo de error
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Obtiene la informacion adicional del contexto
     * 
     * @return Contexto del error
     */
    public Object getContext() {
        return context;
    }
    
    /**
     * Obtiene un mensaje de error completo con codigo
     * 
     * @return Mensaje completo con codigo de error
     */
    public String getFullMessage() {
        return String.format("[%s] %s", errorCode, getMessage());
    }
    
    /**
     * Verifica si la excepcion tiene contexto adicional
     * 
     * @return true si tiene contexto, false en caso contrario
     */
    public boolean hasContext() {
        return context != null;
    }
}
