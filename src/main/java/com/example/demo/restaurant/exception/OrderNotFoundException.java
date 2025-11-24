package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando un pedido no es encontrado
 * 
 * Esta clase es CRITICA para el manejo de errores de pedidos ya que
 * proporciona una excepcion especifica para casos donde un pedido
 * no existe en el sistema. Permite un manejo granular de errores
 * y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para pedidos no encontrados
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta acceder a un pedido que no existe
 */
public class OrderNotFoundException extends RestaurantException {
    
    // Codigo de error especifico para pedidos no encontrados
    private static final String ERROR_CODE = "ORDER_NOT_FOUND";
    
    /**
     * Constructor con ID del pedido
     * 
     * @param orderId ID del pedido no encontrado
     */
    public OrderNotFoundException(Long orderId) {
        super(String.format("Pedido no encontrado con ID: %d", orderId), ERROR_CODE, orderId);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public OrderNotFoundException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public OrderNotFoundException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
