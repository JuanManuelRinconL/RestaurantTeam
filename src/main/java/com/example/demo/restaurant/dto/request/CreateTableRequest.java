package com.example.demo.restaurant.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear una nueva mesa
 * 
 * Esta clase es CRITICA para la gestion de mesas del restaurante ya que
 * incluye validaciones para asegurar datos consistentes en la gestion
 * de mesas. Proporciona validaciones estrictas para mantener la
 * integridad de la configuracion del restaurante.
 * 
 * Caracteristicas principales:
 * - Validaciones estrictas con Bean Validation
 * - Numero de mesa unico y positivo
 * - Capacidad positiva y valida
 * - Descripcion de ubicacion opcional
 * - Asignacion opcional de mesero
 * - Validaciones de consistencia de datos
 * 
 * Uso: Se utiliza en el endpoint POST /tables para crear nuevas mesas
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTableRequest {
    
    // Numero de mesa (debe ser unico en el restaurante)
    @NotNull(message = "El numero de mesa es obligatorio")
    @Positive(message = "El numero de mesa debe ser positivo")
    private Integer tableNumber;
    
    // Capacidad de la mesa (numero de personas que puede acomodar)
    @NotNull(message = "La capacidad es obligatoria")
    @Positive(message = "La capacidad debe ser positiva")
    private Integer capacity;
    
    // Descripcion de la ubicacion de la mesa (opcional)
    @Size(max = 200, message = "La descripcion de ubicacion no puede exceder 200 caracteres")
    private String locationDescription;
    
    // ID del mesero asignado a la mesa (opcional)
    private Long assignedWaiterId;
}
