package com.example.demo.restaurant.entity;

import com.example.demo.restaurant.enums.TableStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Mesa - Representa las mesas del restaurante
 * 
 * Esta entidad es CRITICA para la gestion del restaurante ya que corrige
 * el MER original eliminando la dependencia circular con idPedido. El estado
 * de la mesa se maneja independientemente de los pedidos especificos.
 * 
 * Caracteristicas principales:
 * - Numero de mesa unico para identificacion
 * - Estado de la mesa (disponible, ocupada, reservada, mantenimiento)
 * - Capacidad de la mesa para planificacion
 * - Asignacion de mesero responsable
 * - Relacion con pedidos de la mesa
 * - Metodos de negocio para gestion de estados
 */
@Entity
@jakarta.persistence.Table(name = "tables")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantTable {
    
    // Identificador unico de la mesa (clave primaria)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Numero de mesa unico para identificacion visual
    @NotNull(message = "El numero de mesa es obligatorio")
    @Positive(message = "El numero de mesa debe ser positivo")
    @Column(name = "table_number", unique = true, nullable = false)
    private Integer tableNumber;
    
    // Estado actual de la mesa (disponible, ocupada, reservada, mantenimiento)
    @NotNull(message = "El estado de la mesa es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TableStatus status = TableStatus.DISPONIBLE;
    
    // Capacidad de la mesa en numero de personas
    @Positive(message = "La capacidad debe ser positiva")
    @Column(nullable = false)
    private Integer capacity;
    
    // Descripcion de la ubicacion de la mesa (opcional)
    @Column(name = "location_description")
    private String locationDescription;
    
    // Timestamp de creacion (automatico)
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion (automatico)
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ==================== RELACIONES ====================
    
    // Mesero asignado a esta mesa
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_waiter_id")
    private User assignedWaiter;
    
    // Pedidos realizados en esta mesa
    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Order> orders = new ArrayList<>();
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Verifica si la mesa esta disponible
     * Delegado al enum TableStatus para mantener consistencia
     * 
     * @return true si esta disponible, false en caso contrario
     */
    public boolean isAvailable() {
        return status.isAvailable();
    }
    
    /**
     * Verifica si la mesa puede recibir pedidos
     * Delegado al enum TableStatus para mantener consistencia
     * 
     * @return true si puede recibir pedidos, false en caso contrario
     */
    public boolean canReceiveOrders() {
        return status.canReceiveOrders();
    }
    
    /**
     * Obtiene el pedido activo (no entregado) de la mesa
     * Busca entre todos los pedidos de la mesa el que no este en estado final
     * 
     * @return Pedido activo o null si no hay ninguno
     */
    public Order getActiveOrder() {
        return orders.stream()
                .filter(order -> !order.getStatus().isFinalState())
                .findFirst()
                .orElse(null);
    }
    
    // ==================== METODOS DE NEGOCIO ====================
    
    /**
     * Ocupa la mesa
     * Cambia el estado a OCUPADA solo si la mesa esta disponible
     * 
     * @throws IllegalStateException si la mesa no esta disponible
     */
    public void occupy() {
        if (isAvailable()) {
            this.status = TableStatus.OCUPADA;
        } else {
            throw new IllegalStateException("La mesa no esta disponible para ser ocupada");
        }
    }
    
    /**
     * Libera la mesa
     * Cambia el estado a DISPONIBLE solo si la mesa puede ser liberada
     * 
     * @throws IllegalStateException si la mesa no puede ser liberada
     */
    public void free() {
        if (canReceiveOrders()) {
            this.status = TableStatus.DISPONIBLE;
        } else {
            throw new IllegalStateException("La mesa no puede ser liberada en su estado actual");
        }
    }
    
    /**
     * Reserva la mesa
     * Cambia el estado a RESERVADA solo si la mesa esta disponible
     * 
     * @throws IllegalStateException si la mesa no esta disponible
     */
    public void reserve() {
        if (isAvailable()) {
            this.status = TableStatus.RESERVADA;
        } else {
            throw new IllegalStateException("La mesa no esta disponible para ser reservada");
        }
    }
}
