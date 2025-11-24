package com.example.demo.restaurant.dto.response;

import com.example.demo.restaurant.enums.DishType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para platos
 * 
 * Esta clase es CRITICA para la gestion del menu del restaurante ya que
 * incluye toda la informacion necesaria para el menu y gestion de platos.
 * Proporciona informacion completa y util para el frontend y operaciones
 * del restaurante.
 * 
 * Caracteristicas principales:
 * - Informacion basica del plato (nombre, tipo, precio)
 * - Informacion nutricional (ingredientes, alergenos, calorias)
 * - Estado de disponibilidad y tiempo de preparacion
 * - Metodos de conveniencia para el frontend
 * - Formateo de precios y estados
 * - Colores de estado para interfaz grafica
 * - Validaciones de tipo y disponibilidad
 * 
 * Uso: Se utiliza en respuestas de endpoints que devuelven informacion de platos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishResponse {
    
    // Identificador unico del plato
    private Long id;
    
    // Nombre del plato
    private String name;
    
    // Tipo de plato (solido, liquido, postre, etc.)
    private DishType type;
    
    // Precio del plato en decimales
    private BigDecimal price;
    
    // Descripcion detallada del plato
    private String description;
    
    // Estado de disponibilidad del plato
    private Boolean isAvailable;
    
    // Tiempo estimado de preparacion en minutos
    private Integer preparationTimeMinutes;
    
    // Lista de ingredientes del plato
    private String ingredients;
    
    // Lista de alergenos presentes en el plato
    private String allergens;
    
    // Contenido calorico del plato
    private Integer calories;
    
    // Timestamp de creacion del plato
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion
    private LocalDateTime updatedAt;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Obtiene el nombre descriptivo del tipo para mostrar en el frontend
     * 
     * @return Descripcion del tipo o null si no hay tipo
     */
    public String getTypeDisplayName() {
        return type != null ? type.getDescription() : null;
    }
    
    /**
     * Verifica si el plato es una bebida
     * 
     * @return true si es bebida, false en caso contrario
     */
    public boolean isBeverage() {
        return type != null && type.isBeverage();
    }
    
    /**
     * Verifica si el plato requiere coccion
     * 
     * @return true si requiere coccion, false en caso contrario
     */
    public boolean requiresCooking() {
        return type != null && type.requiresCooking();
    }
    
    /**
     * Obtiene el tiempo de preparacion estimado
     * Usa el tiempo personalizado si esta definido, sino usa el del tipo
     * 
     * @return Tiempo estimado en minutos
     */
    public int getEstimatedPreparationTime() {
        return preparationTimeMinutes != null ? 
               preparationTimeMinutes : 
               (type != null ? type.getEstimatedPreparationTime() : 0);
    }
    
    /**
     * Obtiene el precio formateado para mostrar en el frontend
     * 
     * @return Precio formateado con simbolo de moneda
     */
    public String getPriceFormatted() {
        return price != null ? String.format("$%.2f", price) : "$0.00";
    }
    
    /**
     * Obtiene el estado de disponibilidad como texto
     * 
     * @return Estado de disponibilidad en texto
     */
    public String getAvailabilityStatus() {
        return isAvailable ? "Disponible" : "No disponible";
    }
    
    /**
     * Obtiene el color asociado al estado de disponibilidad
     * 
     * @return Color en formato string para CSS
     */
    public String getAvailabilityColor() {
        return isAvailable ? "green" : "red";
    }
}
