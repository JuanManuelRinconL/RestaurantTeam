package com.example.demo.restaurant.exception;

/**
 * Excepcion lanzada cuando un pago no es encontrado
 * 
 * Esta clase es CRITICA para el manejo de errores de pagos ya que
 * proporciona una excepcion especifica para casos donde un pago
 * no existe en el sistema. Permite un manejo granular de errores
 * y respuestas HTTP apropiadas.
 * 
 * Caracteristicas principales:
 * - Excepcion especifica para pagos no encontrados
 * - Codigo de error personalizado
 * - Soporte para contexto adicional
 * - Integracion con sistema de logging
 * - Manejo consistente de errores HTTP
 * 
 * Uso: Se lanza cuando se intenta acceder a un pago que no existe
 */
public class PaymentNotFoundException extends RestaurantException {
    
    // Codigo de error especifico para pagos no encontrados
    private static final String ERROR_CODE = "PAYMENT_NOT_FOUND";
    
    /**
     * Constructor con ID del pago
     * 
     * @param paymentId ID del pago no encontrado
     */
    public PaymentNotFoundException(Long paymentId) {
        super(String.format("Pago no encontrado con ID: %d", paymentId), ERROR_CODE, paymentId);
    }
    
    /**
     * Constructor con ID del pedido
     * 
     * @param orderId ID del pedido sin pago
     */
    public PaymentNotFoundException(Long orderId, boolean isOrderId) {
        super(String.format("Pago no encontrado para el pedido: %d", orderId), ERROR_CODE, orderId);
    }
    
    /**
     * Constructor con mensaje personalizado
     * 
     * @param message Mensaje personalizado del error
     * @param context Contexto adicional del error
     */
    public PaymentNotFoundException(String message, Object context) {
        super(message, ERROR_CODE, context);
    }
    
    /**
     * Constructor con mensaje y causa
     * 
     * @param message Mensaje del error
     * @param cause Causa original del error
     */
    public PaymentNotFoundException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
