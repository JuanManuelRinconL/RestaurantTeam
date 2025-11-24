package com.example.demo.restaurant.dto.request;

import com.example.demo.restaurant.enums.DishType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para actualizar un plato existente
 * 
 * Esta clase es CRITICA para la gestion del menu del restaurante ya que
 * permite actualizaciones parciales del menu incluyendo precios y
 * disponibilidad. Todos los campos son opcionales para permitir
 * actualizaciones selectivas y cambios dinamicos del menu.
 * 
 * Caracteristicas principales:
 * - Todos los campos son opcionales (no @NotBlank)
 * - Validaciones de formato y longitud cuando se proporcionan
 * - Permite actualizaciones parciales (solo campos especificados)
 * - Actualizacion de precios y disponibilidad
 * - Modificacion de informacion nutricional
 * - Cambio de tipo de plato y descripcion
 * - Validaciones menos estrictas que CreateDishRequest
 * 
 * Uso: Se utiliza en el endpoint PUT /dishes/{id} para actualizar platos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDishRequest {
    
    // Nuevo nombre del plato (opcional para actualizacion)
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String name;
    
    // Nuevo tipo de plato (opcional para actualizacion)
    private DishType type;
    
    // Nuevo precio del plato (opcional para actualizacion)
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal price;
    
    // Nueva descripcion del plato (opcional para actualizacion)
    @Size(max = 500, message = "La descripcion no puede exceder 500 caracteres")
    private String description;
    
    // Nuevo tiempo de preparacion (opcional para actualizacion)
    @Positive(message = "El tiempo de preparacion debe ser positivo")
    private Integer preparationTimeMinutes;
    
    // Nueva lista de ingredientes (opcional para actualizacion)
    @Size(max = 1000, message = "Los ingredientes no pueden exceder 1000 caracteres")
    private String ingredients;
    
    // Nueva lista de alergenos (opcional para actualizacion)
    @Size(max = 500, message = "Los alergenos no pueden exceder 500 caracteres")
    private String allergens;
    
    // Nuevo contenido calorico (opcional para actualizacion)
    @Positive(message = "Las calorias deben ser positivas")
    private Integer calories;
    
    // Nuevo estado de disponibilidad (opcional para actualizacion)
    private Boolean isAvailable;
}
