package com.example.demo.restaurant.entity;

import com.example.demo.restaurant.enums.OrderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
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
 * Entidad Pedido - Representa los pedidos del restaurante
 * 
 * Esta entidad es CRITICA para el flujo de trabajo del restaurante ya que
 * mejora el MER original agregando validaciones de negocio y relaciones
 * mas claras entre entidades. Controla todo el ciclo de vida de un pedido
 * desde su creacion hasta su entrega.
 * 
 * Caracteristicas principales:
 * - Estado del pedido con flujo controlado
 * - Relaciones con cliente, mesero, mesa y detalles
 * - Calculo automatico de totales
 * - Validaciones de reglas de negocio
 * - Metodos para gestion del ciclo de vida
 * - Relacion con pagos
 */
@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    // Identificador unico del pedido (clave primaria)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Estado actual del pedido en el flujo de trabajo
    @NotNull(message = "El estado del pedido es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.SOLICITADO;
    
    // Timestamp de creacion del pedido (automatico)
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion (automatico)
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Notas adicionales del pedido (opcional)
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    // Monto total del pedido calculado automaticamente
    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    // ==================== RELACIONES ====================
    
    // Cliente que realizo el pedido (opcional para pedidos de mesa)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private User client;
    
    // Mesero que atiende el pedido
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "waiter_id")
    private User waiter;
    
    // Mesa donde se realizo el pedido
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id")
    private RestaurantTable table;
    
    // Detalles del pedido (platos y cantidades)
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private List<OrderDetail> orderDetails = new ArrayList<>();
    
    // Pago asociado al pedido (relacion uno a uno)
    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Payment payment;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Verifica si el pedido esta en un estado final
     * Delegado al enum OrderStatus para mantener consistencia
     * 
     * @return true si es estado final, false en caso contrario
     */
    public boolean isFinalState() {
        return status.isFinalState();
    }
    
    /**
     * Verifica si el pedido puede ser modificado
     * Delegado al enum OrderStatus para mantener consistencia
     * 
     * @return true si puede ser modificado, false en caso contrario
     */
    public boolean canBeModified() {
        return status.canBeModified();
    }
    
    /**
     * Verifica si el pedido puede ser cancelado
     * Delegado al enum OrderStatus para mantener consistencia
     * 
     * @return true si puede ser cancelado, false en caso contrario
     */
    public boolean canBeCancelled() {
        return status.canBeCancelled();
    }
    
    /**
     * Verifica si el pedido tiene detalles
     * 
     * @return true si tiene detalles, false en caso contrario
     */
    public boolean hasOrderDetails() {
        return !orderDetails.isEmpty();
    }
    
    /**
     * Obtiene el tiempo transcurrido desde la creacion
     * 
     * @return Tiempo transcurrido en minutos
     */
    public long getElapsedTimeInMinutes() {
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
    }
    
    // ==================== METODOS DE NEGOCIO ====================
    
    /**
     * Avanza el pedido al siguiente estado valido
     * Sigue el flujo definido en OrderStatus
     * 
     * @throws IllegalStateException si no se puede avanzar desde el estado actual
     */
    public void advanceToNextStatus() {
        OrderStatus nextStatus = status.getNextValidStatus();
        if (nextStatus != null) {
            this.status = nextStatus;
        } else {
            throw new IllegalStateException("No se puede avanzar el pedido desde el estado: " + status);
        }
    }
    
    /**
     * Cancela el pedido
     * Cambia el estado a CANCELADO solo si es posible
     * 
     * @throws IllegalStateException si no se puede cancelar en el estado actual
     */
    public void cancel() {
        if (canBeCancelled()) {
            this.status = OrderStatus.CANCELADO;
        } else {
            throw new IllegalStateException("No se puede cancelar el pedido en el estado: " + status);
        }
    }
    
    /**
     * Calcula el total del pedido basado en los detalles
     * Suma todos los subtotales de los detalles
     * 
     * @return Total calculado del pedido
     */
    public BigDecimal calculateTotal() {
        return orderDetails.stream()
                .map(OrderDetail::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * Actualiza el total del pedido
     * Recalcula y actualiza el monto total
     */
    public void updateTotal() {
        this.totalAmount = calculateTotal();
    }
    
    /**
     * Agrega un detalle al pedido
     * Valida que el pedido pueda ser modificado antes de agregar
     * 
     * @param orderDetail Detalle a agregar
     * @throws IllegalStateException si el pedido no puede ser modificado
     */
    public void addOrderDetail(OrderDetail orderDetail) {
        if (!canBeModified()) {
            throw new IllegalStateException("No se puede modificar un pedido en estado: " + status);
        }
        orderDetail.setOrder(this);
        this.orderDetails.add(orderDetail);
        updateTotal();
    }
    
    /**
     * Remueve un detalle del pedido
     * Valida que el pedido pueda ser modificado antes de remover
     * 
     * @param orderDetail Detalle a remover
     * @throws IllegalStateException si el pedido no puede ser modificado
     */
    public void removeOrderDetail(OrderDetail orderDetail) {
        if (!canBeModified()) {
            throw new IllegalStateException("No se puede modificar un pedido en estado: " + status);
        }
        this.orderDetails.remove(orderDetail);
        orderDetail.setOrder(null);
        updateTotal();
    }
}
