package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando se intenta crear una mesa que ya existe
 * 
 * Esta clase es CRITICA para el manejo de errores de mesas ya que
 * proporciona una excepcion especifica para casos donde se intenta
 * crear una mesa con un numero que ya existe en el sistema. Permite
 * un manejo granular de errores y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para mesas duplicadas
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta crear una mesa con numero duplicado
 */
public class TableAlreadyExistsException extends RestaurantException {
    
    // Codigo de error especifico para mesas duplicadas
    private static final String ERROR_CODE = "TABLE_ALREADY_EXISTS";
    
    /**
     * Constructor con numero de mesa duplicado
     * 
     * @param tableNumber Numero de mesa duplicado
     */
    public TableAlreadyExistsException(Integer tableNumber) {
        super(String.format("El numero de mesa ya existe: %d", tableNumber), ERROR_CODE, tableNumber);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public TableAlreadyExistsException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public TableAlreadyExistsException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
