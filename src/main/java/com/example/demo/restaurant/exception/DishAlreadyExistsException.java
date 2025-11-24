package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando se intenta crear un plato que ya existe
 * 
 * Esta clase es CRITICA para el manejo de errores de platos ya que
 * proporciona una excepcion especifica para casos donde se intenta
 * crear un plato con un nombre que ya existe en el sistema. Permite
 * un manejo granular de errores y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para platos duplicados
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta crear un plato con nombre duplicado
 */
public class DishAlreadyExistsException extends RestaurantException {
    
    // Codigo de error especifico para platos duplicados
    private static final String ERROR_CODE = "DISH_ALREADY_EXISTS";
    
    /**
     * Constructor con nombre de plato duplicado
     * 
     * @param dishName Nombre de plato duplicado
     */
    public DishAlreadyExistsException(String dishName) {
        super(String.format("El nombre del plato ya existe: %s", dishName), ERROR_CODE, dishName);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public DishAlreadyExistsException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public DishAlreadyExistsException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
