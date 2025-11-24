package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando se intenta realizar una operacion invalida
 * 
 * Esta clase es CRITICA para el manejo de errores de operaciones ya que
 * proporciona una excepcion especifica para casos donde se intenta
 * realizar una operacion que no es valida en el contexto actual.
 * Permite un manejo granular de errores y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para operaciones invalidas
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta realizar una operacion no permitida
 */
public class InvalidOperationException extends RestaurantException {
    
    // Codigo de error especifico para operaciones invalidas
    private static final String ERROR_CODE = "INVALID_OPERATION";
    
    /**
     * Constructor con mensaje de operacion invalida
     * 
     * @param operation Operacion que no es valida
     * @param context Contexto donde no es valida la operacion
     */
    public InvalidOperationException(String operation, String context) {
        super(String.format("Operacion '%s' no es valida en el contexto: %s", operation, context), 
              ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public InvalidOperationException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public InvalidOperationException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
    
    /**
     * Constructor con mensaje, contexto y causa
     * 
     * @param message Mensaje del error
     * @param context Contexto adicional del error
     * @param cause Causa original del error
     */
    public InvalidOperationException(String message, Object context, Throwable cause) {
        super(message, ERROR_CODE, context, cause);
    }
}
