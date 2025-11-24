package com.example.demo.restaurant.dto.request;

import com.example.demo.restaurant.enums.DishType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para crear un nuevo plato
 * 
 * Esta clase es CRITICA para la gestion del menu del restaurante ya que
 * incluye validaciones estrictas para datos del menu y precios consistentes.
 * Proporciona validaciones completas para mantener la calidad y consistencia
 * de la informacion del menu.
 * 
 * Caracteristicas principales:
 * - Validaciones estrictas con Bean Validation
 * - Nombre del plato unico y obligatorio
 * - Tipo de plato obligatorio
 * - Precio positivo y valido
 * - Informacion nutricional opcional
 * - Tiempo de preparacion opcional
 * - Estado de disponibilidad por defecto
 * - Validaciones de longitud y formato
 * 
 * Uso: Se utiliza en el endpoint POST /dishes para crear nuevos platos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDishRequest {
    
    // Nombre del plato (debe ser unico en el menu)
    @NotBlank(message = "El nombre del plato es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String name;
    
    // Tipo de plato (solido, liquido, postre, etc.)
    @NotNull(message = "El tipo de plato es obligatorio")
    private DishType type;
    
    // Precio del plato en decimales
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    private BigDecimal price;
    
    // Descripcion detallada del plato (opcional)
    @Size(max = 500, message = "La descripcion no puede exceder 500 caracteres")
    private String description;
    
    // Tiempo estimado de preparacion en minutos (opcional)
    @Positive(message = "El tiempo de preparacion debe ser positivo")
    private Integer preparationTimeMinutes;
    
    // Lista de ingredientes del plato (opcional)
    @Size(max = 1000, message = "Los ingredientes no pueden exceder 1000 caracteres")
    private String ingredients;
    
    // Lista de alergenos presentes en el plato (opcional)
    @Size(max = 500, message = "Los alergenos no pueden exceder 500 caracteres")
    private String allergens;
    
    // Contenido calorico del plato (opcional)
    @Positive(message = "Las calorias deben ser positivas")
    private Integer calories;
    
    // Estado de disponibilidad del plato (por defecto disponible)
    @Builder.Default
    private Boolean isAvailable = true;
}
