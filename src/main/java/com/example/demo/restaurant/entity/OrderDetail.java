package com.example.demo.restaurant.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad DetallePedido - Representa los detalles de un pedido
 * 
 * Esta entidad es CRITICA para la integridad de los datos ya que representa
 * cada plato individual dentro de un pedido. Debe manejar correctamente las
 * relaciones con Order y Dish, asi como los calculos de subtotales.
 * 
 * Caracteristicas principales:
 * - Relacion con pedido y plato especifico
 * - Cantidad del plato solicitado
 * - Precio unitario y subtotal calculado
 * - Instrucciones especiales del cliente
 * - Validaciones de integridad de datos
 * - Metodos de negocio para calculos
 */
@Entity
@Table(name = "order_details")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetail {
    
    // Identificador unico del detalle (clave primaria)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Cantidad del plato solicitado
    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser positiva")
    @Column(nullable = false)
    private Integer quantity;
    
    // Precio unitario del plato al momento del pedido
    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    // Subtotal calculado (cantidad * precio unitario)
    @Column(name = "subtotal", precision = 10, scale = 2)
    private BigDecimal subtotal;
    
    // Instrucciones especiales del cliente para este plato
    @Column(name = "special_instructions", columnDefinition = "TEXT")
    private String specialInstructions;
    
    // Timestamp de creacion (automatico)
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion (automatico)
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ==================== RELACIONES ====================
    
    // Pedido al que pertenece este detalle
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    // Plato que se solicita en este detalle
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dish_id", nullable = false)
    private Dish dish;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Verifica si el detalle tiene instrucciones especiales
     * 
     * @return true si tiene instrucciones, false en caso contrario
     */
    public boolean hasSpecialInstructions() {
        return specialInstructions != null && !specialInstructions.trim().isEmpty();
    }
    
    /**
     * Obtiene el nombre del plato
     * 
     * @return Nombre del plato o mensaje de no disponible
     */
    public String getDishName() {
        return dish != null ? dish.getName() : "Plato no disponible";
    }
    
    /**
     * Verifica si el plato esta disponible
     * 
     * @return true si el plato esta disponible, false en caso contrario
     */
    public boolean isDishAvailable() {
        return dish != null && dish.isAvailableForOrder();
    }
    
    // ==================== METODOS DE NEGOCIO ====================
    
    /**
     * Calcula el subtotal basado en cantidad y precio unitario
     * 
     * @return Subtotal calculado
     */
    public BigDecimal calculateSubtotal() {
        if (unitPrice != null && quantity != null) {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * Actualiza el subtotal
     * Recalcula y actualiza el subtotal
     */
    public void updateSubtotal() {
        this.subtotal = calculateSubtotal();
    }
    
    /**
     * Establece el precio unitario desde el plato
     * Toma el precio actual del plato y recalcula el subtotal
     */
    public void setUnitPriceFromDish() {
        if (dish != null && dish.getPrice() != null) {
            this.unitPrice = dish.getPrice();
            updateSubtotal();
        }
    }
    
    /**
     * Actualiza la cantidad y recalcula el subtotal
     * Valida que la nueva cantidad sea valida
     * 
     * @param newQuantity Nueva cantidad del plato
     * @throws IllegalArgumentException si la cantidad no es valida
     */
    public void updateQuantity(Integer newQuantity) {
        if (newQuantity == null || newQuantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        this.quantity = newQuantity;
        updateSubtotal();
    }
    
    // ==================== CALLBACKS DE JPA ====================
    
    /**
     * Callback que se ejecuta antes de persistir o actualizar
     * Recalcula automaticamente el subtotal
     */
    @PrePersist
    @PreUpdate
    private void calculateSubtotalOnSave() {
        updateSubtotal();
    }
}
