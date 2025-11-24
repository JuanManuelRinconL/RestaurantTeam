package com.example.demo.restaurant.dto.response;

import com.example.demo.restaurant.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta para pedidos
 * 
 * Esta clase es CRITICA para la gestion de pedidos del restaurante ya que
 * incluye informacion completa del pedido y sus detalles para facilitar
 * la gestion y seguimiento. Proporciona informacion completa y util para
 * el frontend y operaciones del restaurante.
 * 
 * Caracteristicas principales:
 * - Informacion basica del pedido (ID, estado, total, timestamps)
 * - Informacion del cliente, mesero y mesa
 * - Lista completa de detalles del pedido
 * - Estado del pago asociado
 * - Metodos de conveniencia para el frontend
 * - Colores de estado para interfaz grafica
 * - Calculos de tiempo y cantidad de items
 * - Validaciones de estado y pago
 * 
 * Uso: Se utiliza en respuestas de endpoints que devuelven informacion de pedidos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    
    // Identificador unico del pedido
    private Long id;
    
    // Estado actual del pedido
    private OrderStatus status;
    
    // Notas adicionales del pedido
    private String notes;
    
    // Monto total del pedido
    private BigDecimal totalAmount;
    
    // Timestamp de creacion del pedido
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion
    private LocalDateTime updatedAt;
    
    // ==================== INFORMACION DEL CLIENTE ====================
    
    // ID del cliente que realizo el pedido
    private Long clientId;
    
    // Nombre del cliente
    private String clientName;
    
    // ==================== INFORMACION DEL MESERO ====================
    
    // ID del mesero que atiende el pedido
    private Long waiterId;
    
    // Nombre del mesero
    private String waiterName;
    
    // ==================== INFORMACION DE LA MESA ====================
    
    // ID de la mesa donde se realizo el pedido
    private Long tableId;
    
    // Numero de la mesa
    private Integer tableNumber;
    
    // ==================== DETALLES DEL PEDIDO ====================
    
    // Lista de detalles del pedido (platos y cantidades)
    private List<OrderDetailResponse> orderDetails;
    
    // ==================== INFORMACION DEL PAGO ====================
    
    // ID del pago asociado al pedido
    private Long paymentId;
    
    // Estado del pago
    private String paymentStatus;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Obtiene el nombre descriptivo del estado para mostrar en el frontend
     * 
     * @return Descripcion del estado o null si no hay estado
     */
    public String getStatusDisplayName() {
        return status != null ? status.getDescription() : null;
    }
    
    /**
     * Obtiene el monto total formateado para mostrar en el frontend
     * 
     * @return Monto total formateado con simbolo de moneda
     */
    public String getTotalAmountFormatted() {
        return totalAmount != null ? String.format("$%.2f", totalAmount) : "$0.00";
    }
    
    /**
     * Verifica si el pedido esta en un estado final
     * 
     * @return true si es estado final, false en caso contrario
     */
    public boolean isFinalState() {
        return status != null && status.isFinalState();
    }
    
    /**
     * Verifica si el pedido puede ser modificado
     * 
     * @return true si puede ser modificado, false en caso contrario
     */
    public boolean canBeModified() {
        return status != null && status.canBeModified();
    }
    
    /**
     * Verifica si el pedido puede ser cancelado
     * 
     * @return true si puede ser cancelado, false en caso contrario
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }
    
    /**
     * Obtiene el color asociado al estado para la interfaz grafica
     * 
     * @return Color en formato string para CSS
     */
    public String getStatusColor() {
        return switch (status) {
            case SOLICITADO -> "blue";
            case EN_PREPARACION -> "orange";
            case LISTO -> "yellow";
            case SERVIDO -> "green";
            case ENTREGADO -> "darkgreen";
            case CANCELADO -> "red";
            default -> "gray";
        };
    }
    
    /**
     * Obtiene el tiempo transcurrido desde la creacion del pedido
     * 
     * @return Tiempo transcurrido en minutos
     */
    public long getElapsedTimeInMinutes() {
        return createdAt != null ? 
               java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes() : 0;
    }
    
    /**
     * Obtiene el total de items en el pedido
     * 
     * @return Total de items sumando todas las cantidades
     */
    public int getTotalItems() {
        return orderDetails != null ? 
               orderDetails.stream().mapToInt(OrderDetailResponse::getQuantity).sum() : 0;
    }
    
    /**
     * Verifica si el pedido tiene un pago asociado
     * 
     * @return true si tiene pago, false en caso contrario
     */
    public boolean hasPayment() {
        return paymentId != null;
    }
    
    /**
     * Verifica si el pedido esta pagado
     * 
     * @return true si el pago fue completado exitosamente, false en caso contrario
     */
    public boolean isPaid() {
        return "COMPLETED".equals(paymentStatus) || "SUCCESS".equals(paymentStatus);
    }
}
