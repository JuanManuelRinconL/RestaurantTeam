package com.example.demo.restaurant.dto.request;

import com.example.demo.restaurant.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para crear un nuevo pago
 * 
 * Esta clase es CRITICA para la gestion financiera del restaurante ya que
 * incluye validaciones estrictas para transacciones financieras y datos
 * de pago seguros. Proporciona validaciones completas para mantener la
 * integridad financiera y la seguridad de las transacciones.
 * 
 * Caracteristicas principales:
 * - Validaciones estrictas con Bean Validation
 * - ID del pedido obligatorio
 * - Metodo de pago obligatorio
 * - Monto positivo y valido
 * - Referencias de transaccion opcionales
 * - Notas adicionales opcionales
 * - Validaciones de seguridad financiera
 * 
 * Uso: Se utiliza en el endpoint POST /payments para crear nuevos pagos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentRequest {
    
    // ID del pedido al que se asocia el pago (obligatorio)
    @NotNull(message = "El ID del pedido es obligatorio")
    private Long orderId;
    
    // Metodo de pago utilizado (obligatorio)
    @NotNull(message = "El metodo de pago es obligatorio")
    private PaymentMethod paymentMethod;
    
    // Monto del pago en decimales (obligatorio)
    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El monto debe ser mayor a 0")
    private BigDecimal amount;
    
    // ID de transaccion del procesador de pagos (opcional)
    @Size(max = 100, message = "El ID de transaccion no puede exceder 100 caracteres")
    private String transactionId;
    
    // Referencia de pago para auditoria (opcional)
    @Size(max = 100, message = "La referencia de pago no puede exceder 100 caracteres")
    private String paymentReference;
    
    // Notas adicionales del pago (opcional)
    @Size(max = 500, message = "Las notas no pueden exceder 500 caracteres")
    private String notes;
}
