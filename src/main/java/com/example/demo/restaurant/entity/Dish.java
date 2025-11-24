package com.example.demo.restaurant.entity;

import com.example.demo.restaurant.enums.DishType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Plato - Representa los platos del menu del restaurante
 * 
 * Esta entidad es CRITICA para la gestion del menu ya que extiende el MER original
 * agregando los campos faltantes (tipo y descripcion) y mejorando la estructura
 * de datos para un mejor control del inventario y preparacion.
 * 
 * Caracteristicas principales:
 * - Informacion basica del plato (nombre, precio, descripcion)
 * - Clasificacion por tipo (solido, liquido, postre, etc.)
 * - Informacion nutricional (calorias, ingredientes, alergenos)
 * - Control de disponibilidad y tiempo de preparacion
 * - Relacion con detalles de pedidos
 * - Metodos de negocio para gestion del menu
 */
@Entity
@Table(name = "dishes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dish {
    
    // Identificador unico del plato (clave primaria)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Nombre del plato
    @NotBlank(message = "El nombre del plato es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Column(nullable = false)
    private String name;
    
    // Tipo de plato (solido, liquido, postre, entrada, principal, acompanamiento)
    @NotNull(message = "El tipo de plato es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DishType type;
    
    // Precio del plato en decimales
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    // Descripcion detallada del plato
    @Size(max = 500, message = "La descripcion no puede exceder 500 caracteres")
    @Column(columnDefinition = "TEXT")
    private String description;
    
    // Estado de disponibilidad del plato en el menu
    @Builder.Default
    @Column(name = "is_available")
    private Boolean isAvailable = true;
    
    // Tiempo estimado de preparacion en minutos
    @Column(name = "preparation_time_minutes")
    private Integer preparationTimeMinutes;
    
    // Lista de ingredientes del plato
    @Column(name = "ingredients", columnDefinition = "TEXT")
    private String ingredients;
    
    // Lista de alergenos presentes en el plato
    @Column(name = "allergens", columnDefinition = "TEXT")
    private String allergens;
    
    // Contenido calorico del plato
    @Column(name = "calories")
    private Integer calories;
    
    // Timestamp de creacion (automatico)
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion (automatico)
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ==================== RELACIONES ====================
    
    // Detalles de pedidos que incluyen este plato
    @OneToMany(mappedBy = "dish", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderDetail> orderDetails = new ArrayList<>();
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Verifica si el plato esta disponible para pedidos
     * Un plato esta disponible si esta activo y tiene precio valido
     * 
     * @return true si esta disponible para pedidos, false en caso contrario
     */
    public boolean isAvailableForOrder() {
        return isAvailable && price.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Verifica si el plato es una bebida
     * Delegado al enum DishType para mantener consistencia
     * 
     * @return true si es bebida, false en caso contrario
     */
    public boolean isBeverage() {
        return type.isBeverage();
    }
    
    /**
     * Verifica si el plato requiere coccion
     * Delegado al enum DishType para mantener consistencia
     * 
     * @return true si requiere coccion, false en caso contrario
     */
    public boolean requiresCooking() {
        return type.requiresCooking();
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
               type.getEstimatedPreparationTime();
    }
    
    // ==================== METODOS DE NEGOCIO ====================
    
    /**
     * Desactiva el plato del menu
     * Cambia el estado a no disponible para que no aparezca en pedidos
     */
    public void deactivate() {
        this.isAvailable = false;
    }
    
    /**
     * Activa el plato en el menu
     * Cambia el estado a disponible para que aparezca en pedidos
     */
    public void activate() {
        this.isAvailable = true;
    }
    
    /**
     * Actualiza el precio del plato
     * Valida que el nuevo precio sea valido antes de actualizar
     * 
     * @param newPrice Nuevo precio del plato
     * @throws IllegalArgumentException si el precio no es valido
     */
    public void updatePrice(BigDecimal newPrice) {
        if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        this.price = newPrice;
    }
}
