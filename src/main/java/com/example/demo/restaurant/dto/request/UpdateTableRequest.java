package com.example.demo.restaurant.dto.request;

import com.example.demo.restaurant.enums.TableStatus;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para actualizar una mesa existente
 * 
 * Esta clase es CRITICA para la gestion de mesas del restaurante ya que
 * permite actualizaciones parciales del estado y asignacion de meseros.
 * Todos los campos son opcionales para permitir actualizaciones selectivas
 * y cambios de estado durante la operacion del restaurante.
 * 
 * Caracteristicas principales:
 * - Todos los campos son opcionales (no @NotBlank)
 * - Validaciones de formato y longitud cuando se proporcionan
 * - Permite actualizaciones parciales (solo campos especificados)
 * - Cambio de estado de mesa (disponible, ocupada, reservada, mantenimiento)
 * - Asignacion y reasignacion de meseros
 * - Actualizacion de capacidad y ubicacion
 * 
 * Uso: Se utiliza en el endpoint PUT /tables/{id} para actualizar mesas
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTableRequest {
    
    // Nuevo numero de mesa (opcional para actualizacion)
    @Positive(message = "El numero de mesa debe ser positivo")
    private Integer tableNumber;
    
    // Nueva capacidad de la mesa (opcional para actualizacion)
    @Positive(message = "La capacidad debe ser positiva")
    private Integer capacity;
    
    // Nuevo estado de la mesa (opcional para actualizacion)
    private TableStatus status;
    
    // Nueva descripcion de ubicacion (opcional para actualizacion)
    @Size(max = 200, message = "La descripcion de ubicacion no puede exceder 200 caracteres")
    private String locationDescription;
    
    // ID del nuevo mesero asignado (opcional para actualizacion)
    private Long assignedWaiterId;
}
