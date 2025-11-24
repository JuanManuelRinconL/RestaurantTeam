package com.example.demo.restaurant.dto.response;

import com.example.demo.restaurant.enums.TableStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de respuesta para mesas
 * 
 * Esta clase es CRITICA para la gestion de mesas del restaurante ya que
 * incluye informacion del estado actual y pedido activo para facilitar
 * la gestion de mesas. Proporciona informacion completa y util para
 * el frontend y operaciones del restaurante.
 * 
 * Caracteristicas principales:
 * - Informacion basica de la mesa (numero, capacidad, ubicacion)
 * - Estado actual de la mesa con descripcion
 * - Informacion del mesero asignado
 * - Estado del pedido activo
 * - Metodos de conveniencia para el frontend
 * - Colores de estado para interfaz grafica
 * - Validaciones de disponibilidad y capacidad
 * 
 * Uso: Se utiliza en respuestas de endpoints que devuelven informacion de mesas
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableResponse {
    
    // Identificador unico de la mesa
    private Long id;
    
    // Numero de la mesa
    private Integer tableNumber;
    
    // Estado actual de la mesa
    private TableStatus status;
    
    // Capacidad de la mesa (numero de personas)
    private Integer capacity;
    
    // Descripcion de la ubicacion de la mesa
    private String locationDescription;
    
    // Timestamp de creacion de la mesa
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion
    private LocalDateTime updatedAt;
    
    // ==================== INFORMACION DEL MESERO ====================
    
    // ID del mesero asignado a la mesa
    private Long assignedWaiterId;
    
    // Nombre del mesero asignado
    private String assignedWaiterName;
    
    // ==================== INFORMACION DEL PEDIDO ACTIVO ====================
    
    // ID del pedido activo en la mesa
    private Long activeOrderId;
    
    // Indica si la mesa tiene un pedido activo
    private Boolean hasActiveOrder;
    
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
     * Verifica si la mesa esta disponible
     * 
     * @return true si la mesa esta disponible, false en caso contrario
     */
    public boolean isAvailable() {
        return status != null && status.isAvailable();
    }
    
    /**
     * Verifica si la mesa puede recibir pedidos
     * 
     * @return true si la mesa puede recibir pedidos, false en caso contrario
     */
    public boolean canReceiveOrders() {
        return status != null && status.canReceiveOrders();
    }
    
    /**
     * Obtiene el color asociado al estado para la interfaz grafica
     * 
     * @return Color en formato string para CSS
     */
    public String getStatusColor() {
        return switch (status) {
            case DISPONIBLE -> "green";
            case OCUPADA -> "red";
            case RESERVADA -> "yellow";
            case MANTENIMIENTO -> "gray";
            default -> "white";
        };
    }
}
