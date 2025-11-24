package com.example.demo.restaurant.service;

import com.example.demo.restaurant.dto.request.CreatePaymentRequest;
import com.example.demo.restaurant.dto.response.PaymentResponse;
import com.example.demo.restaurant.entity.Order;
import com.example.demo.restaurant.entity.Payment;
import com.example.demo.restaurant.enums.PaymentMethod;
import com.example.demo.restaurant.repository.OrderRepository;
import com.example.demo.restaurant.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para la gestion de pagos
 * 
 * Este servicio es CRITICO para la gestion financiera del restaurante ya que
 * incluye toda la logica de negocio para operaciones de pagos, validaciones
 * financieras y gestion de transacciones. Proporciona metodos transaccionales
 * para mantener la integridad de los datos financieros.
 * 
 * Caracteristicas principales:
 * - Operaciones CRUD completas para pagos
 * - Validaciones de negocio y financieras
 * - Gestion de estados de pago
 * - Validaciones de montos y metodos
 * - Integracion con procesadores de pago
 * - Paginacion para consultas grandes
 * - Transacciones para integridad de datos
 * - Logging para auditoria financiera
 * 
 * Uso: Se utiliza en controladores para operaciones de gestion de pagos
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PaymentService {
    
    // Repositorio para operaciones de base de datos de pagos
    private final PaymentRepository paymentRepository;
    
    // Repositorio para operaciones de pedidos
    private final OrderRepository orderRepository;
    
    // ==================== METODOS DE CREACION ====================
    
    /**
     * Crea un nuevo pago en el sistema
     * 
     * Este metodo es CRITICO para la gestion financiera ya que valida la
     * integridad del pago, verifica el pedido y calcula los montos.
     * 
     * @param request DTO con los datos del pago a crear
     * @return PaymentResponse con los datos del pago creado
     * @throws IllegalArgumentException si hay problemas de validacion
     */
    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        log.info("Creando nuevo pago para pedido: {}", request.getOrderId());
        
        // Validar que el pedido existe
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + request.getOrderId()));
        
        // Validar que el pedido puede ser pagado
        if (!order.getStatus().isFinalState()) {
            throw new IllegalArgumentException("El pedido no puede ser pagado en su estado actual: " + order.getStatus());
        }
        
        // Validar que no hay pago existente
        if (paymentRepository.findByOrder_Id(request.getOrderId()).isPresent()) {
            throw new IllegalArgumentException("El pedido ya tiene un pago asociado");
        }
        
        // Validar que el monto coincide con el total del pedido
        if (request.getAmount().compareTo(order.getTotalAmount()) != 0) {
            throw new IllegalArgumentException("El monto del pago no coincide con el total del pedido");
        }
        
        // Crear entidad pago
        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(request.getPaymentMethod())
                .amount(request.getAmount())
                .transactionId(request.getTransactionId())
                .paymentReference(request.getPaymentReference())
                .notes(request.getNotes())
                .paymentStatus("PENDING")
                .build();
        
        // Guardar pago
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Pago creado exitosamente con ID: {}", savedPayment.getId());
        
        return mapToPaymentResponse(savedPayment);
    }
    
    // ==================== METODOS DE CONSULTA ====================
    
    /**
     * Obtiene un pago por su ID
     * 
     * @param id ID del pago a buscar
     * @return PaymentResponse con los datos del pago
     * @throws IllegalArgumentException si el pago no existe
     */
    public PaymentResponse getPaymentById(Long id) {
        log.debug("Buscando pago por ID: {}", id);
        
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado con ID: " + id));
        
        return mapToPaymentResponse(payment);
    }
    
    /**
     * Obtiene un pago por ID de pedido
     * 
     * @param orderId ID del pedido
     * @return PaymentResponse con los datos del pago
     * @throws IllegalArgumentException si el pago no existe
     */
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        log.debug("Buscando pago por ID de pedido: {}", orderId);
        
        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado para el pedido: " + orderId));
        
        return mapToPaymentResponse(payment);
    }
    
    /**
     * Obtiene todos los pagos con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Page con pagos paginados
     */
    public Page<PaymentResponse> getAllPayments(Pageable pageable) {
        log.debug("Obteniendo todos los pagos con paginacion: {}", pageable);
        
        Page<Payment> payments = paymentRepository.findAll(pageable);
        return payments.map(this::mapToPaymentResponse);
    }
    
    /**
     * Obtiene pagos exitosos
     * 
     * @return Lista de pagos exitosos
     */
    public List<PaymentResponse> getSuccessfulPayments() {
        log.debug("Obteniendo pagos exitosos");
        
        List<Payment> payments = paymentRepository.findSuccessfulPayments();
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }
    
    /**
     * Obtiene pagos pendientes
     * 
     * @return Lista de pagos pendientes
     */
    public List<PaymentResponse> getPendingPayments() {
        log.debug("Obteniendo pagos pendientes");
        
        List<Payment> payments = paymentRepository.findPendingPayments();
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }
    
    /**
     * Obtiene pagos fallidos
     * 
     * @return Lista de pagos fallidos
     */
    public List<PaymentResponse> getFailedPayments() {
        log.debug("Obteniendo pagos fallidos");
        
        List<Payment> payments = paymentRepository.findFailedPayments();
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }
    
    /**
     * Obtiene pagos por metodo de pago
     * 
     * @param paymentMethod Metodo de pago
     * @return Lista de pagos con el metodo especificado
     */
    public List<PaymentResponse> getPaymentsByMethod(PaymentMethod paymentMethod) {
        log.debug("Obteniendo pagos por metodo: {}", paymentMethod);
        
        List<Payment> payments = paymentRepository.findByPaymentMethod(paymentMethod);
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }
    
    /**
     * Obtiene pagos por rango de monto
     * 
     * @param minAmount Monto minimo
     * @param maxAmount Monto maximo
     * @return Lista de pagos en el rango de monto especificado
     */
    public List<PaymentResponse> getPaymentsByAmountRange(BigDecimal minAmount, BigDecimal maxAmount) {
        log.debug("Obteniendo pagos por rango de monto: {} - {}", minAmount, maxAmount);
        
        List<Payment> payments = paymentRepository.findByAmountRange(minAmount, maxAmount);
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }
    
    /**
     * Obtiene pagos por rango de fechas
     * 
     * @param startDate Fecha de inicio
     * @param endDate Fecha de fin
     * @return Lista de pagos en el rango de fechas especificado
     */
    public List<PaymentResponse> getPaymentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Obteniendo pagos por rango de fechas: {} - {}", startDate, endDate);
        
        List<Payment> payments = paymentRepository.findByDateRange(startDate, endDate);
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }
    
    /**
     * Obtiene pagos por mesa
     * 
     * @param tableId ID de la mesa
     * @return Lista de pagos de la mesa especificada
     */
    public List<PaymentResponse> getPaymentsByTable(Long tableId) {
        log.debug("Obteniendo pagos por mesa: {}", tableId);
        
        List<Payment> payments = paymentRepository.findByTableId(tableId);
        return payments.stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }
    
    // ==================== METODOS DE GESTION DE ESTADO ====================
    
    /**
     * Marca un pago como exitoso
     * 
     * @param id ID del pago
     * @param transactionId ID de transaccion del procesador de pagos
     * @return PaymentResponse con los datos del pago actualizado
     * @throws IllegalArgumentException si el pago no existe
     */
    @Transactional
    public PaymentResponse markPaymentAsSuccessful(Long id, String transactionId) {
        log.info("Marcando pago como exitoso con ID: {}", id);
        
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado con ID: " + id));
        
        payment.markAsSuccessful(transactionId);
        Payment updatedPayment = paymentRepository.save(payment);
        
        log.info("Pago marcado como exitoso con ID: {}", id);
        return mapToPaymentResponse(updatedPayment);
    }
    
    /**
     * Marca un pago como fallido
     * 
     * @param id ID del pago
     * @param reason Razon del fallo
     * @return PaymentResponse con los datos del pago actualizado
     * @throws IllegalArgumentException si el pago no existe
     */
    @Transactional
    public PaymentResponse markPaymentAsFailed(Long id, String reason) {
        log.info("Marcando pago como fallido con ID: {}", id);
        
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado con ID: " + id));
        
        payment.markAsFailed(reason);
        Payment updatedPayment = paymentRepository.save(payment);
        
        log.info("Pago marcado como fallido con ID: {}", id);
        return mapToPaymentResponse(updatedPayment);
    }
    
    /**
     * Marca un pago como pendiente
     * 
     * @param id ID del pago
     * @return PaymentResponse con los datos del pago actualizado
     * @throws IllegalArgumentException si el pago no existe
     */
    @Transactional
    public PaymentResponse markPaymentAsPending(Long id) {
        log.info("Marcando pago como pendiente con ID: {}", id);
        
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado con ID: " + id));
        
        payment.markAsPending();
        Payment updatedPayment = paymentRepository.save(payment);
        
        log.info("Pago marcado como pendiente con ID: {}", id);
        return mapToPaymentResponse(updatedPayment);
    }
    
    // ==================== METODOS DE VALIDACION ====================
    
    /**
     * Verifica si un pago existe para un pedido
     * 
     * @param orderId ID del pedido
     * @return true si existe pago, false en caso contrario
     */
    public boolean hasPaymentForOrder(Long orderId) {
        return paymentRepository.findByOrder_Id(orderId).isPresent();
    }
    
    /**
     * Verifica si un pago es exitoso
     * 
     * @param paymentId ID del pago
     * @return true si el pago es exitoso, false en caso contrario
     */
    public boolean isPaymentSuccessful(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(Payment::isSuccessful)
                .orElse(false);
    }
    
    /**
     * Verifica si un pago esta pendiente
     * 
     * @param paymentId ID del pago
     * @return true si el pago esta pendiente, false en caso contrario
     */
    public boolean isPaymentPending(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(Payment::isPending)
                .orElse(false);
    }
    
    // ==================== METODOS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de pagos por metodo
     * 
     * @return Lista de estadisticas por metodo
     */
    public List<Object[]> getPaymentStatisticsByMethod() {
        log.debug("Obteniendo estadisticas de pagos por metodo");
        return paymentRepository.getPaymentStatisticsByMethod();
    }
    
    /**
     * Obtiene estadisticas de pagos por dia
     * 
     * @return Lista de estadisticas por dia
     */
    public List<Object[]> getPaymentStatisticsByDay() {
        log.debug("Obteniendo estadisticas de pagos por dia");
        return paymentRepository.getPaymentStatisticsByDay();
    }
    
    /**
     * Cuenta pagos exitosos
     * 
     * @return Cantidad de pagos exitosos
     */
    public long countSuccessfulPayments() {
        return paymentRepository.countByPaymentStatus("COMPLETED") + 
               paymentRepository.countByPaymentStatus("SUCCESS");
    }
    
    /**
     * Cuenta pagos pendientes
     * 
     * @return Cantidad de pagos pendientes
     */
    public long countPendingPayments() {
        return paymentRepository.countByPaymentStatus("PENDING");
    }
    
    /**
     * Obtiene el total de ingresos
     * 
     * @return Total de ingresos
     */
    public BigDecimal getTotalRevenue() {
        return paymentRepository.getTotalRevenue();
    }
    
    /**
     * Obtiene el total de ingresos por rango de fechas
     * 
     * @param startDate Fecha de inicio
     * @param endDate Fecha de fin
     * @return Total de ingresos en el rango de fechas
     */
    public BigDecimal getTotalRevenueByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentRepository.getTotalRevenueByDateRange(startDate, endDate);
    }
    
    // ==================== METODOS PRIVADOS ====================
    
    /**
     * Mapea una entidad Payment a PaymentResponse
     * 
     * @param payment Entidad Payment a mapear
     * @return PaymentResponse mapeado
     */
    private PaymentResponse mapToPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .paymentMethod(payment.getPaymentMethod())
                .amount(payment.getAmount())
                .transactionId(payment.getTransactionId())
                .paymentStatus(payment.getPaymentStatus())
                .paymentReference(payment.getPaymentReference())
                .notes(payment.getNotes())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .orderId(payment.getOrder() != null ? payment.getOrder().getId() : null)
                .tableNumber(payment.getTableNumber())
                .orderTotal(payment.getOrder() != null ? payment.getOrder().getTotalAmount() : null)
                .build();
    }
}
