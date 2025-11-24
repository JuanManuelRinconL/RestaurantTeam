package com.example.demo.restaurant.dto.response;

import com.example.demo.restaurant.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para pagos
 * 
 * Esta clase es CRITICA para la gestion financiera del restaurante ya que
 * incluye informacion de transacciones financieras sin exponer datos
 * sensibles. Proporciona informacion completa y segura para el frontend
 * y operaciones del restaurante.
 * 
 * Caracteristicas principales:
 * - Informacion basica del pago (metodo, monto, estado)
 * - Referencias de transaccion para auditoria
 * - Informacion del pedido asociado
 * - Metodos de conveniencia para el frontend
 * - Formateo de montos y estados
 * - Colores de estado para interfaz grafica
 * - Validaciones de metodos de pago
 * - Seguridad financiera (sin datos sensibles)
 * 
 * Uso: Se utiliza en respuestas de endpoints que devuelven informacion de pagos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    
    // Identificador unico del pago
    private Long id;
    
    // Metodo de pago utilizado
    private PaymentMethod paymentMethod;
    
    // Monto del pago en decimales
    private BigDecimal amount;
    
    // ID de transaccion del procesador de pagos
    private String transactionId;
    
    // Estado del pago
    private String paymentStatus;
    
    // Referencia de pago para auditoria
    private String paymentReference;
    
    // Notas adicionales del pago
    private String notes;
    
    // Timestamp de creacion del pago
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion
    private LocalDateTime updatedAt;
    
    // ==================== INFORMACION DEL PEDIDO ASOCIADO ====================
    
    // ID del pedido asociado al pago
    private Long orderId;
    
    // Numero de mesa del pedido
    private Integer tableNumber;
    
    // Total del pedido
    private BigDecimal orderTotal;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Obtiene el nombre descriptivo del metodo de pago para mostrar en el frontend
     * 
     * @return Descripcion del metodo de pago o null si no hay metodo
     */
    public String getPaymentMethodDisplayName() {
        return paymentMethod != null ? paymentMethod.getDescription() : null;
    }
    
    /**
     * Obtiene el monto formateado para mostrar en el frontend
     * 
     * @return Monto formateado con simbolo de moneda
     */
    public String getAmountFormatted() {
        return amount != null ? String.format("$%.2f", amount) : "$0.00";
    }
    
    /**
     * Obtiene el total del pedido formateado para mostrar en el frontend
     * 
     * @return Total del pedido formateado con simbolo de moneda
     */
    public String getOrderTotalFormatted() {
        return orderTotal != null ? String.format("$%.2f", orderTotal) : "$0.00";
    }
    
    /**
     * Verifica si el pago fue exitoso
     * 
     * @return true si el pago fue completado exitosamente, false en caso contrario
     */
    public boolean isSuccessful() {
        return "COMPLETED".equals(paymentStatus) || "SUCCESS".equals(paymentStatus);
    }
    
    /**
     * Verifica si el pago esta pendiente
     * 
     * @return true si el pago esta pendiente, false en caso contrario
     */
    public boolean isPending() {
        return "PENDING".equals(paymentStatus) || paymentStatus == null;
    }
    
    /**
     * Verifica si el pago fallo
     * 
     * @return true si el pago fallo o fue cancelado, false en caso contrario
     */
    public boolean isFailed() {
        return "FAILED".equals(paymentStatus) || "CANCELLED".equals(paymentStatus);
    }
    
    /**
     * Obtiene el color asociado al estado del pago para la interfaz grafica
     * 
     * @return Color en formato string para CSS
     */
    public String getStatusColor() {
        return switch (paymentStatus) {
            case "COMPLETED", "SUCCESS" -> "green";
            case "PENDING" -> "yellow";
            case "FAILED", "CANCELLED" -> "red";
            default -> "gray";
        };
    }
    
    /**
     * Obtiene el nombre descriptivo del estado del pago para mostrar en el frontend
     * 
     * @return Estado del pago en texto descriptivo
     */
    public String getStatusDisplayName() {
        return switch (paymentStatus) {
            case "COMPLETED", "SUCCESS" -> "Completado";
            case "PENDING" -> "Pendiente";
            case "FAILED" -> "Fallido";
            case "CANCELLED" -> "Cancelado";
            default -> "Desconocido";
        };
    }
    
    /**
     * Verifica si el metodo de pago requiere validacion adicional
     * 
     * @return true si requiere validacion, false en caso contrario
     */
    public boolean requiresValidation() {
        return paymentMethod != null && paymentMethod.requiresValidation();
    }
    
    /**
     * Verifica si el metodo de pago es digital
     * 
     * @return true si es digital, false en caso contrario
     */
    public boolean isDigitalPayment() {
        return paymentMethod != null && paymentMethod.isDigital();
    }
    
    /**
     * Verifica si el monto del pago coincide con el total del pedido
     * 
     * @return true si el monto coincide, false en caso contrario
     */
    public boolean matchesOrderTotal() {
        return orderTotal != null && amount != null && 
               amount.compareTo(orderTotal) == 0;
    }
}
