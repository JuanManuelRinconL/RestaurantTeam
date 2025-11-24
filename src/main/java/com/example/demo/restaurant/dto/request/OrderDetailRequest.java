package com.example.demo.restaurant.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para detalles de pedido
 * 
 * Esta clase es CRITICA para la gestion de detalles de pedidos ya que
 * incluye validaciones para asegurar pedidos validos y cantidades
 * consistentes. Proporciona validaciones estrictas para mantener la
 * integridad de cada item del pedido.
 * 
 * Caracteristicas principales:
 * - Validaciones estrictas con Bean Validation
 * - ID del plato obligatorio y positivo
 * - Cantidad obligatoria y positiva
 * - Instrucciones especiales opcionales
 * - Validaciones de consistencia de datos
 * - Soporte para personalizacion de platos
 * 
 * Uso: Se utiliza dentro de CreateOrderRequest para definir los platos del pedido
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailRequest {
    
    // ID del plato solicitado (obligatorio)
    @NotNull(message = "El ID del plato es obligatorio")
    @Positive(message = "El ID del plato debe ser positivo")
    private Long dishId;
    
    // Cantidad del plato solicitado (obligatorio)
    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser positiva")
    private Integer quantity;
    
    // Instrucciones especiales del cliente para este plato (opcional)
    @Size(max = 200, message = "Las instrucciones especiales no pueden exceder 200 caracteres")
    private String specialInstructions;
}
