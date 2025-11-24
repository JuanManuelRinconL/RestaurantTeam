package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando una mesa no es encontrada
 * 
 * Esta clase es CRITICA para el manejo de errores de mesas ya que
 * proporciona una excepcion especifica para casos donde una mesa
 * no existe en el sistema. Permite un manejo granular de errores
 * y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para mesas no encontradas
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta acceder a una mesa que no existe
 */
public class TableNotFoundException extends RestaurantException {
    
    // Codigo de error especifico para mesas no encontradas
    private static final String ERROR_CODE = "TABLE_NOT_FOUND";
    
    /**
     * Constructor con ID de la mesa
     * 
     * @param tableId ID de la mesa no encontrada
     */
    public TableNotFoundException(Long tableId) {
        super(String.format("Mesa no encontrada con ID: %d", tableId), ERROR_CODE, tableId);
    }
    
    /**
     * Constructor con numero de mesa
     * 
     * @param tableNumber Numero de la mesa no encontrada
     */
    public TableNotFoundException(Integer tableNumber) {
        super(String.format("Mesa no encontrada con numero: %d", tableNumber), ERROR_CODE, tableNumber);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public TableNotFoundException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public TableNotFoundException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
