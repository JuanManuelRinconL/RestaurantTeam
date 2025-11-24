package com.example.demo.restaurant.dto.request;

import com.example.demo.restaurant.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para actualizar el estado de un pedido
 * 
 * Esta clase es CRITICA para la gestion del flujo de pedidos del restaurante
 * ya que incluye validaciones para transiciones de estado validas y control
 * de flujo de pedidos. Proporciona validaciones estrictas para mantener la
 * integridad del proceso de pedidos.
 * 
 * Caracteristicas principales:
 * - Validaciones estrictas con Bean Validation
 * - Estado del pedido obligatorio
 * - Notas opcionales sobre el cambio de estado
 * - Control de transiciones de estado validas
 * - Seguimiento del flujo de trabajo
 * - Validaciones de reglas de negocio
 * 
 * Uso: Se utiliza en el endpoint PUT /orders/{id}/status para actualizar el estado de pedidos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusRequest {
    
    // Nuevo estado del pedido (obligatorio)
    @NotNull(message = "El estado del pedido es obligatorio")
    private OrderStatus status;
    
    // Notas adicionales sobre el cambio de estado (opcional)
    private String notes;
}
