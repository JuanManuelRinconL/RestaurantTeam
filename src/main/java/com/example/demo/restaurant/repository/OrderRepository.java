package com.example.demo.restaurant.repository;

import com.example.demo.restaurant.entity.Order;
import com.example.demo.restaurant.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Order
 * 
 * Este repositorio es CRITICO para la gestion de pedidos del restaurante ya que
 * incluye consultas optimizadas para gestion de pedidos, seguimiento de estados
 * y estadisticas de ventas. Proporciona metodos para controlar el flujo de
 * trabajo de pedidos y analizar el rendimiento del restaurante.
 * 
 * Caracteristicas principales:
 * - Metodos automaticos de Spring Data JPA
 * - Consultas personalizadas con @Query (JPQL y SQL nativo)
 * - Gestion de estados de pedidos (activos, completados, cancelados)
 * - Seguimiento de pedidos por mesa, cliente y mesero
 * - Consultas de tiempo de espera y rendimiento
 * - Estadisticas de ventas y analisis de datos
 * - Validaciones de reglas de negocio
 * - Consultas de performance con proyecciones
 * - Analisis de pagos y transacciones
 * 
 * Uso: Se utiliza en servicios para operaciones de gestion de pedidos
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // ==================== METODOS AUTOMATICOS ====================
    
    /**
     * Busca pedidos por estado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param status Estado del pedido a buscar
     * @return Lista de pedidos con el estado especificado
     */
    List<Order> findByStatus(OrderStatus status);
    
    /**
     * Busca pedidos por mesa
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param tableId ID de la mesa
     * @return Lista de pedidos de la mesa especificada
     */
    List<Order> findByTableId(Long tableId);
    
    /**
     * Busca pedidos por cliente
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param clientId ID del cliente
     * @return Lista de pedidos del cliente especificado
     */
    List<Order> findByClientId(Long clientId);
    
    /**
     * Busca pedidos por mesero
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param waiterId ID del mesero
     * @return Lista de pedidos del mesero especificado
     */
    List<Order> findByWaiterId(Long waiterId);
    
    /**
     * Cuenta pedidos por estado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param status Estado del pedido a contar
     * @return Cantidad de pedidos con el estado especificado
     */
    long countByStatus(OrderStatus status);
    
    /**
     * Cuenta pedidos por mesa
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param tableId ID de la mesa
     * @return Cantidad de pedidos de la mesa especificada
     */
    long countByTableId(Long tableId);
    
    // ==================== CONSULTAS PERSONALIZADAS ====================
    
    /**
     * Busca pedidos activos (no finalizados)
     * Consulta JPQL para obtener pedidos en proceso
     * 
     * @return Lista de pedidos activos ordenados por fecha de creacion
     */
    @Query("SELECT o FROM Order o WHERE o.status NOT IN ('ENTREGADO', 'CANCELADO') ORDER BY o.createdAt ASC")
    List<Order> findActiveOrders();
    
    /**
     * Busca pedidos finalizados
     * Consulta JPQL para obtener pedidos completados o cancelados
     * 
     * @return Lista de pedidos finalizados ordenados por fecha de creacion
     */
    @Query("SELECT o FROM Order o WHERE o.status IN ('ENTREGADO', 'CANCELADO') ORDER BY o.createdAt DESC")
    List<Order> findCompletedOrders();
    
    /**
     * Busca pedido activo de una mesa especifica
     * Consulta JPQL para encontrar el pedido en proceso de una mesa
     * 
     * @param tableId ID de la mesa
     * @return Optional con el pedido activo de la mesa
     */
    @Query("SELECT o FROM Order o WHERE o.table.id = :tableId AND o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    Optional<Order> findActiveOrderByTableId(@Param("tableId") Long tableId);
    
    /**
     * Busca pedidos por estado y rango de fechas
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findOrdersByStatusAndDateRange(
        @Param("status") OrderStatus status,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Busca pedidos por múltiples estados
     */
    @Query("SELECT o FROM Order o WHERE o.status IN :statuses ORDER BY o.createdAt ASC")
    List<Order> findOrdersByStatuses(@Param("statuses") List<OrderStatus> statuses);
    
    /**
     * Busca pedidos por mesa y estado
     */
    @Query("SELECT o FROM Order o WHERE o.table.id = :tableId AND o.status = :status ORDER BY o.createdAt DESC")
    List<Order> findOrdersByTableAndStatus(@Param("tableId") Long tableId, @Param("status") OrderStatus status);
    
    /**
     * Busca pedidos por cliente y estado
     */
    @Query("SELECT o FROM Order o WHERE o.client.id = :clientId AND o.status = :status ORDER BY o.createdAt DESC")
    List<Order> findOrdersByClientAndStatus(@Param("clientId") Long clientId, @Param("status") OrderStatus status);
    
    /**
     * Busca pedidos por mesero y estado
     */
    @Query("SELECT o FROM Order o WHERE o.waiter.id = :waiterId AND o.status = :status ORDER BY o.createdAt DESC")
    List<Order> findOrdersByWaiterAndStatus(@Param("waiterId") Long waiterId, @Param("status") OrderStatus status);
    
    /**
     * Busca pedidos creados en un rango de fechas
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findOrdersByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Busca pedidos por monto total
     */
    @Query("SELECT o FROM Order o WHERE o.totalAmount BETWEEN :minAmount AND :maxAmount ORDER BY o.totalAmount DESC")
    List<Order> findOrdersByAmountRange(
        @Param("minAmount") java.math.BigDecimal minAmount,
        @Param("maxAmount") java.math.BigDecimal maxAmount
    );
    
    /**
     * Busca pedidos pendientes de pago
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'ENTREGADO' AND o.payment IS NULL ORDER BY o.createdAt ASC")
    List<Order> findOrdersPendingPayment();
    
    /**
     * Busca pedidos con pagos completados
     */
    @Query("SELECT o FROM Order o WHERE o.payment IS NOT NULL AND o.payment.paymentStatus = 'COMPLETED' ORDER BY o.createdAt DESC")
    List<Order> findOrdersWithCompletedPayment();
    
    /**
     * Busca pedidos por tiempo de espera
     */
    @Query("SELECT o FROM Order o WHERE o.status IN ('SOLICITADO', 'EN_PREPARACION') AND o.createdAt < :cutoffTime ORDER BY o.createdAt ASC")
    List<Order> findOrdersWithLongWaitTime(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    // ==================== CONSULTAS DE ESTADÍSTICAS ====================
    
    /**
     * Obtiene estadísticas de pedidos por estado
     */
    @Query(value = "SELECT status, COUNT(*) as count FROM orders GROUP BY status", nativeQuery = true)
    List<Object[]> getOrderStatisticsByStatus();
    
    /**
     * Obtiene estadísticas de pedidos por día
     */
    @Query(value = "SELECT DATE(created_at) as date, COUNT(*) as count FROM orders GROUP BY DATE(created_at) ORDER BY date DESC", nativeQuery = true)
    List<Object[]> getOrderStatisticsByDay();
    
    /**
     * Obtiene estadísticas de pedidos por mes
     */
    @Query(value = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, COUNT(*) as count FROM orders GROUP BY DATE_FORMAT(created_at, '%Y-%m') ORDER BY month DESC", nativeQuery = true)
    List<Object[]> getOrderStatisticsByMonth();
    
    /**
     * Obtiene estadísticas de pedidos por mesero
     */
    @Query("SELECT o.waiter.fullName, COUNT(o) FROM Order o WHERE o.waiter IS NOT NULL GROUP BY o.waiter.id, o.waiter.fullName ORDER BY COUNT(o) DESC")
    List<Object[]> getOrderStatisticsByWaiter();
    
    /**
     * Obtiene estadísticas de pedidos por mesa
     */
    @Query("SELECT o.table.tableNumber, COUNT(o) FROM Order o WHERE o.table IS NOT NULL GROUP BY o.table.id, o.table.tableNumber ORDER BY COUNT(o) DESC")
    List<Object[]> getOrderStatisticsByTable();
    
    /**
     * Obtiene estadísticas de ventas por día
     */
    @Query(value = "SELECT DATE(created_at) as date, SUM(total_amount) as total_sales FROM orders WHERE status = 'ENTREGADO' GROUP BY DATE(created_at) ORDER BY date DESC", nativeQuery = true)
    List<Object[]> getSalesStatisticsByDay();
    
    /**
     * Obtiene estadísticas de ventas por mes
     */
    @Query(value = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, SUM(total_amount) as total_sales FROM orders WHERE status = 'ENTREGADO' GROUP BY DATE_FORMAT(created_at, '%Y-%m') ORDER BY month DESC", nativeQuery = true)
    List<Object[]> getSalesStatisticsByMonth();
    
    /**
     * Cuenta pedidos activos
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    long countActiveOrders();
    
    /**
     * Cuenta pedidos completados
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'ENTREGADO'")
    long countCompletedOrders();
    
    /**
     * Cuenta pedidos cancelados
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'CANCELADO'")
    long countCancelledOrders();
    
    /**
     * Obtiene el total de ventas
     */
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'ENTREGADO'")
    java.math.BigDecimal getTotalSales();
    
    /**
     * Obtiene el total de ventas por rango de fechas
     */
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'ENTREGADO' AND o.createdAt BETWEEN :startDate AND :endDate")
    java.math.BigDecimal getTotalSalesByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    // ==================== CONSULTAS DE VALIDACIÓN ====================
    
    /**
     * Verifica si una mesa tiene pedidos activos
     */
    @Query("SELECT COUNT(o) > 0 FROM Order o WHERE o.table.id = :tableId AND o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    boolean hasActiveOrders(@Param("tableId") Long tableId);
    
    /**
     * Verifica si un cliente tiene pedidos activos
     */
    @Query("SELECT COUNT(o) > 0 FROM Order o WHERE o.client.id = :clientId AND o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    boolean hasActiveOrdersByClient(@Param("clientId") Long clientId);
    
    /**
     * Verifica si un mesero tiene pedidos activos
     */
    @Query("SELECT COUNT(o) > 0 FROM Order o WHERE o.waiter.id = :waiterId AND o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    boolean hasActiveOrdersByWaiter(@Param("waiterId") Long waiterId);
    
    // ==================== CONSULTAS DE PERFORMANCE ====================
    
    /**
     * Busca pedidos con información básica
     */
    @Query("SELECT o.id, o.status, o.totalAmount, o.createdAt, t.tableNumber, u.fullName FROM Order o LEFT JOIN o.table t LEFT JOIN o.waiter u ORDER BY o.createdAt DESC")
    List<Object[]> findOrdersBasicInfo();
    
    /**
     * Busca pedidos activos con información básica
     */
    @Query("SELECT o.id, o.status, o.totalAmount, o.createdAt, t.tableNumber, u.fullName FROM Order o LEFT JOIN o.table t LEFT JOIN o.waiter u WHERE o.status NOT IN ('ENTREGADO', 'CANCELADO') ORDER BY o.createdAt ASC")
    List<Object[]> findActiveOrdersBasicInfo();
    
    /**
     * Busca pedidos por mesa con información básica
     */
    @Query("SELECT o.id, o.status, o.totalAmount, o.createdAt FROM Order o WHERE o.table.id = :tableId ORDER BY o.createdAt DESC")
    List<Object[]> findOrdersByTableBasicInfo(@Param("tableId") Long tableId);
}
