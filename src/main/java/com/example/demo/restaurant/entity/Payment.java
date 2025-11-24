package com.example.demo.restaurant.entity;

import com.example.demo.restaurant.enums.PaymentMethod;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad Pago - Representa los pagos de los pedidos
 * 
 * Esta entidad es CRITICA para el sistema ya que maneja informacion financiera
 * sensible y debe implementar validaciones estrictas de seguridad. Cada pago
 * esta asociado a un pedido y contiene informacion de la transaccion.
 * 
 * Caracteristicas principales:
 * - Metodo de pago utilizado
 * - Monto de la transaccion
 * - Estado del pago (pendiente, completado, fallido)
 * - Referencias de transaccion para auditoria
 * - Relacion uno a uno con pedidos
 * - Validaciones de seguridad financiera
 */
@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    
    // Identificador unico del pago (clave primaria)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Metodo de pago utilizado (efectivo, tarjeta, QR, etc.)
    @NotNull(message = "El metodo de pago es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;
    
    // Monto del pago en decimales
    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El monto debe ser mayor a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    // ID de transaccion del procesador de pagos
    @Column(name = "transaction_id")
    private String transactionId;
    
    // Estado del pago (PENDING, COMPLETED, FAILED, CANCELLED)
    @Column(name = "payment_status")
    private String paymentStatus;
    
    // Referencia de pago para auditoria
    @Column(name = "payment_reference")
    private String paymentReference;
    
    // Notas adicionales del pago
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    // Timestamp de creacion (automatico)
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion (automatico)
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ==================== RELACIONES ====================
    
    // Pedido asociado a este pago (relacion uno a uno)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Verifica si el pago es exitoso
     * 
     * @return true si el pago fue completado exitosamente, false en caso contrario
     */
    public boolean isSuccessful() {
        return "COMPLETED".equals(paymentStatus) || "SUCCESS".equals(paymentStatus);
    }
    
    /**
     * Verifica si el pago esta pendiente
     * 
     * @return true si el pago esta pendiente, false en caso contrario
     */
    public boolean isPending() {
        return "PENDING".equals(paymentStatus) || paymentStatus == null;
    }
    
    /**
     * Verifica si el pago fallo
     * 
     * @return true si el pago fallo o fue cancelado, false en caso contrario
     */
    public boolean isFailed() {
        return "FAILED".equals(paymentStatus) || "CANCELLED".equals(paymentStatus);
    }
    
    /**
     * Verifica si el metodo de pago requiere validacion adicional
     * Delegado al enum PaymentMethod para mantener consistencia
     * 
     * @return true si requiere validacion, false en caso contrario
     */
    public boolean requiresValidation() {
        return paymentMethod.requiresValidation();
    }
    
    /**
     * Verifica si el metodo de pago es digital
     * Delegado al enum PaymentMethod para mantener consistencia
     * 
     * @return true si es digital, false en caso contrario
     */
    public boolean isDigitalPayment() {
        return paymentMethod.isDigital();
    }
    
    /**
     * Verifica si el monto coincide con el total del pedido
     * 
     * @return true si el monto coincide, false en caso contrario
     */
    public boolean matchesOrderTotal() {
        if (order != null && order.getTotalAmount() != null) {
            return amount.compareTo(order.getTotalAmount()) == 0;
        }
        return false;
    }
    
    /**
     * Obtiene el ID del pedido asociado
     * 
     * @return ID del pedido o null si no hay pedido asociado
     */
    public Long getOrderId() {
        return order != null ? order.getId() : null;
    }
    
    /**
     * Obtiene el numero de mesa del pedido
     * 
     * @return Numero de mesa o null si no hay mesa asociada
     */
    public Integer getTableNumber() {
        return order != null && order.getTable() != null ? 
               order.getTable().getTableNumber() : null;
    }
    
    // ==================== METODOS DE NEGOCIO ====================
    
    /**
     * Marca el pago como exitoso
     * Actualiza el estado y guarda el ID de transaccion
     * 
     * @param transactionId ID de transaccion del procesador de pagos
     */
    public void markAsSuccessful(String transactionId) {
        this.paymentStatus = "COMPLETED";
        this.transactionId = transactionId;
    }
    
    /**
     * Marca el pago como fallido
     * Actualiza el estado y guarda la razon del fallo
     * 
     * @param reason Razon del fallo del pago
     */
    public void markAsFailed(String reason) {
        this.paymentStatus = "FAILED";
        this.notes = reason;
    }
    
    /**
     * Marca el pago como pendiente
     * Cambia el estado a pendiente para procesamiento posterior
     */
    public void markAsPending() {
        this.paymentStatus = "PENDING";
    }
}
