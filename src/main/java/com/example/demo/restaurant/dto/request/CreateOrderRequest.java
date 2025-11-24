package com.example.demo.restaurant.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para crear un nuevo pedido
 * 
 * Esta clase es CRITICA para la gestion de pedidos del restaurante ya que
 * incluye validaciones complejas para asegurar pedidos validos y datos
 * consistentes. Proporciona validaciones estrictas para mantener la
 * integridad de los pedidos y la experiencia del cliente.
 * 
 * Caracteristicas principales:
 * - Validaciones estrictas con Bean Validation
 * - Mesa obligatoria para el pedido
 * - Lista de platos con validaciones anidadas
 * - Notas opcionales del cliente
 * - Cliente opcional (para pedidos de clientes registrados)
 * - Validaciones de consistencia de datos
 * - Soporte para pedidos de mesa y cliente
 * 
 * Uso: Se utiliza en el endpoint POST /orders para crear nuevos pedidos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    
    // ID de la mesa donde se realiza el pedido (obligatorio)
    @NotNull(message = "El ID de la mesa es obligatorio")
    private Long tableId;
    
    // Lista de platos del pedido con validaciones anidadas
    @Valid
    @NotNull(message = "La lista de platos es obligatoria")
    @Size(min = 1, message = "Debe incluir al menos un plato")
    private List<OrderDetailRequest> orderDetails;
    
    // Notas adicionales del cliente (opcional)
    @Size(max = 500, message = "Las notas no pueden exceder 500 caracteres")
    private String notes;
    
    // ID del cliente registrado (opcional para pedidos de clientes registrados)
    private Long clientId;
}
