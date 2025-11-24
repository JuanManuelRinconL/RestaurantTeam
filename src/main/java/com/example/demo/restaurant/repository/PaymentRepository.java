package com.example.demo.restaurant.repository;

import com.example.demo.restaurant.entity.Payment;
import com.example.demo.restaurant.enums.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Payment
 * 
 * Este repositorio es CRITICO para la gestion financiera del restaurante ya que
 * incluye consultas optimizadas para gestion de pagos, analisis financiero y
 * estadisticas de transacciones. Proporciona metodos para controlar el flujo
 * de pagos y analizar el rendimiento financiero del restaurante.
 * 
 * Caracteristicas principales:
 * - Metodos automaticos de Spring Data JPA
 * - Consultas personalizadas con @Query (JPQL y SQL nativo)
 * - Gestion de estados de pago (exitoso, pendiente, fallido)
 * - Analisis financiero y estadisticas de ingresos
 * - Consultas por metodo de pago y rango de montos
 * - Seguimiento de transacciones y referencias
 * - Validaciones de reglas de negocio financiero
 * - Consultas de performance con proyecciones
 * - Analisis de tendencias de pago
 * 
 * Uso: Se utiliza en servicios para operaciones de gestion de pagos
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    // ==================== METODOS AUTOMATICOS ====================
    
    /**
     * Busca pago por pedido
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param orderId ID del pedido
     * @return Optional con el pago del pedido especificado
     */
    Optional<Payment> findByOrder_Id(Long orderId);
    
    /**
     * Busca pagos por metodo
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param paymentMethod Metodo de pago
     * @return Lista de pagos con el metodo especificado
     */
    List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);
    
    /**
     * Busca pagos por estado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param paymentStatus Estado del pago
     * @return Lista de pagos con el estado especificado
     */
    List<Payment> findByPaymentStatus(String paymentStatus);
    
    /**
     * Busca pago por ID de transaccion
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param transactionId ID de transaccion
     * @return Optional con el pago de la transaccion especificada
     */
    Optional<Payment> findByTransactionId(String transactionId);
    
    /**
     * Cuenta pagos por metodo
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param paymentMethod Metodo de pago
     * @return Cantidad de pagos con el metodo especificado
     */
    long countByPaymentMethod(PaymentMethod paymentMethod);
    
    /**
     * Cuenta pagos por estado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param paymentStatus Estado del pago
     * @return Cantidad de pagos con el estado especificado
     */
    long countByPaymentStatus(String paymentStatus);
    
    // ==================== CONSULTAS PERSONALIZADAS ====================
    
    /**
     * Busca pagos exitosos
     * Consulta JPQL para obtener pagos completados exitosamente
     * 
     * @return Lista de pagos exitosos ordenados por fecha de creacion
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS') ORDER BY p.createdAt DESC")
    List<Payment> findSuccessfulPayments();
    
    /**
     * Busca pagos pendientes
     * Consulta JPQL para obtener pagos en estado pendiente
     * 
     * @return Lista de pagos pendientes ordenados por fecha de creacion
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentStatus = 'PENDING' OR p.paymentStatus IS NULL ORDER BY p.createdAt ASC")
    List<Payment> findPendingPayments();
    
    /**
     * Busca pagos fallidos
     * Consulta JPQL para obtener pagos fallidos o cancelados
     * 
     * @return Lista de pagos fallidos ordenados por fecha de creacion
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentStatus IN ('FAILED', 'CANCELLED') ORDER BY p.createdAt DESC")
    List<Payment> findFailedPayments();
    
    /**
     * Busca pagos por método y estado
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentMethod = :method AND p.paymentStatus = :status ORDER BY p.createdAt DESC")
    List<Payment> findByPaymentMethodAndStatus(
        @Param("method") PaymentMethod paymentMethod,
        @Param("status") String paymentStatus
    );
    
    /**
     * Busca pagos por rango de monto
     */
    @Query("SELECT p FROM Payment p WHERE p.amount BETWEEN :minAmount AND :maxAmount ORDER BY p.amount DESC")
    List<Payment> findByAmountRange(
        @Param("minAmount") BigDecimal minAmount,
        @Param("maxAmount") BigDecimal maxAmount
    );
    
    /**
     * Busca pagos por rango de fechas
     */
    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Payment> findByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Busca pagos por mesa
     */
    @Query("SELECT p FROM Payment p JOIN p.order o WHERE o.table.id = :tableId ORDER BY p.createdAt DESC")
    List<Payment> findByTableId(@Param("tableId") Long tableId);
    
    /**
     * Busca pagos por cliente
     */
    @Query("SELECT p FROM Payment p JOIN p.order o WHERE o.client.id = :clientId ORDER BY p.createdAt DESC")
    List<Payment> findByClientId(@Param("clientId") Long clientId);
    
    /**
     * Busca pagos por mesero
     */
    @Query("SELECT p FROM Payment p JOIN p.order o WHERE o.waiter.id = :waiterId ORDER BY p.createdAt DESC")
    List<Payment> findByWaiterId(@Param("waiterId") Long waiterId);
    
    /**
     * Busca pagos con información del pedido
     */
    @Query("SELECT p FROM Payment p JOIN FETCH p.order o WHERE p.id = :paymentId")
    Optional<Payment> findByIdWithOrder(@Param("paymentId") Long paymentId);
    
    /**
     * Busca pagos con información completa
     */
    @Query("SELECT p FROM Payment p JOIN FETCH p.order o JOIN FETCH o.table t WHERE p.id = :paymentId")
    Optional<Payment> findByIdWithCompleteInfo(@Param("paymentId") Long paymentId);
    
    /**
     * Busca pagos por referencia
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentReference = :reference")
    Optional<Payment> findByPaymentReference(@Param("reference") String reference);
    
    // ==================== CONSULTAS DE ESTADÍSTICAS ====================
    
    /**
     * Obtiene estadísticas de pagos por método
     */
    @Query(value = "SELECT payment_method, COUNT(*) as count, SUM(amount) as total_amount FROM payments WHERE payment_status = 'COMPLETED' GROUP BY payment_method", nativeQuery = true)
    List<Object[]> getPaymentStatisticsByMethod();
    
    /**
     * Obtiene estadísticas de pagos por estado
     */
    @Query(value = "SELECT payment_status, COUNT(*) as count, SUM(amount) as total_amount FROM payments GROUP BY payment_status", nativeQuery = true)
    List<Object[]> getPaymentStatisticsByStatus();
    
    /**
     * Obtiene estadísticas de pagos por día
     */
    @Query(value = "SELECT DATE(created_at) as date, COUNT(*) as count, SUM(amount) as total_amount FROM payments WHERE payment_status = 'COMPLETED' GROUP BY DATE(created_at) ORDER BY date DESC", nativeQuery = true)
    List<Object[]> getPaymentStatisticsByDay();
    
    /**
     * Obtiene estadísticas de pagos por mes
     */
    @Query(value = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, COUNT(*) as count, SUM(amount) as total_amount FROM payments WHERE payment_status = 'COMPLETED' GROUP BY DATE_FORMAT(created_at, '%Y-%m') ORDER BY month DESC", nativeQuery = true)
    List<Object[]> getPaymentStatisticsByMonth();
    
    /**
     * Obtiene estadísticas de pagos por rango de monto
     */
    @Query(value = "SELECT " +
                   "CASE " +
                   "WHEN amount < 10 THEN '0-10' " +
                   "WHEN amount < 25 THEN '10-25' " +
                   "WHEN amount < 50 THEN '25-50' " +
                   "WHEN amount < 100 THEN '50-100' " +
                   "ELSE '100+' " +
                   "END as amount_range, " +
                   "COUNT(*) as count, " +
                   "SUM(amount) as total_amount " +
                   "FROM payments WHERE payment_status = 'COMPLETED' GROUP BY amount_range", nativeQuery = true)
    List<Object[]> getPaymentStatisticsByAmountRange();
    
    /**
     * Cuenta pagos exitosos
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS')")
    long countSuccessfulPayments();
    
    /**
     * Cuenta pagos pendientes
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = 'PENDING' OR p.paymentStatus IS NULL")
    long countPendingPayments();
    
    /**
     * Cuenta pagos fallidos
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus IN ('FAILED', 'CANCELLED')")
    long countFailedPayments();
    
    /**
     * Obtiene el total de ingresos
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS')")
    BigDecimal getTotalRevenue();
    
    /**
     * Obtiene el total de ingresos por método de pago
     */
    @Query("SELECT p.paymentMethod, SUM(p.amount) FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS') GROUP BY p.paymentMethod")
    List<Object[]> getTotalRevenueByPaymentMethod();
    
    /**
     * Obtiene el total de ingresos por rango de fechas
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS') AND p.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalRevenueByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Obtiene el promedio de pago
     */
    @Query("SELECT AVG(p.amount) FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS')")
    BigDecimal getAveragePaymentAmount();
    
    /**
     * Obtiene el pago más alto
     */
    @Query("SELECT MAX(p.amount) FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS')")
    BigDecimal getHighestPaymentAmount();
    
    /**
     * Obtiene el pago más bajo
     */
    @Query("SELECT MIN(p.amount) FROM Payment p WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS')")
    BigDecimal getLowestPaymentAmount();
    
    // ==================== CONSULTAS DE VALIDACIÓN ====================
    
    /**
     * Verifica si un pedido tiene pago
     */
    @Query("SELECT COUNT(p) > 0 FROM Payment p WHERE p.order.id = :orderId")
    boolean hasPayment(@Param("orderId") Long orderId);
    
    /**
     * Verifica si un pedido tiene pago exitoso
     */
    @Query("SELECT COUNT(p) > 0 FROM Payment p WHERE p.order.id = :orderId AND p.paymentStatus IN ('COMPLETED', 'SUCCESS')")
    boolean hasSuccessfulPayment(@Param("orderId") Long orderId);
    
    /**
     * Verifica si un ID de transacción existe
     */
    @Query("SELECT COUNT(p) > 0 FROM Payment p WHERE p.transactionId = :transactionId")
    boolean existsByTransactionId(@Param("transactionId") String transactionId);
    
    /**
     * Verifica si una referencia de pago existe
     */
    @Query("SELECT COUNT(p) > 0 FROM Payment p WHERE p.paymentReference = :reference")
    boolean existsByPaymentReference(@Param("reference") String reference);
    
    // ==================== CONSULTAS DE PERFORMANCE ====================
    
    /**
     * Busca pagos con información básica
     */
    @Query("SELECT p.id, p.paymentMethod, p.amount, p.paymentStatus, p.createdAt, o.id, t.tableNumber FROM Payment p JOIN p.order o JOIN o.table t ORDER BY p.createdAt DESC")
    List<Object[]> findPaymentsBasicInfo();
    
    /**
     * Busca pagos exitosos con información básica
     */
    @Query("SELECT p.id, p.paymentMethod, p.amount, p.createdAt, o.id, t.tableNumber FROM Payment p JOIN p.order o JOIN o.table t WHERE p.paymentStatus IN ('COMPLETED', 'SUCCESS') ORDER BY p.createdAt DESC")
    List<Object[]> findSuccessfulPaymentsBasicInfo();
    
    /**
     * Busca pagos por método con información básica
     */
    @Query("SELECT p.id, p.amount, p.paymentStatus, p.createdAt, o.id, t.tableNumber FROM Payment p JOIN p.order o JOIN o.table t WHERE p.paymentMethod = :method ORDER BY p.createdAt DESC")
    List<Object[]> findPaymentsByMethodBasicInfo(@Param("method") PaymentMethod paymentMethod);
}
