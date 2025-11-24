package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando un plato no es encontrado
 * 
 * Esta clase es CRITICA para el manejo de errores de platos ya que
 * proporciona una excepcion especifica para casos donde un plato
 * no existe en el sistema. Permite un manejo granular de errores
 * y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para platos no encontrados
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta acceder a un plato que no existe
 */
public class DishNotFoundException extends RestaurantException {
    
    // Codigo de error especifico para platos no encontrados
    private static final String ERROR_CODE = "DISH_NOT_FOUND";
    
    /**
     * Constructor con ID del plato
     * 
     * @param dishId ID del plato no encontrado
     */
    public DishNotFoundException(Long dishId) {
        super(String.format("Plato no encontrado con ID: %d", dishId), ERROR_CODE, dishId);
    }
    
    /**
     * Constructor con nombre del plato
     * 
     * @param dishName Nombre del plato no encontrado
     */
    public DishNotFoundException(String dishName) {
        super(String.format("Plato no encontrado con nombre: %s", dishName), ERROR_CODE, dishName);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public DishNotFoundException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public DishNotFoundException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
