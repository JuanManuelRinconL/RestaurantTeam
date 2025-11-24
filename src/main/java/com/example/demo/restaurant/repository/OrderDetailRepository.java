package com.example.demo.restaurant.repository;

import com.example.demo.restaurant.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio para la entidad OrderDetail
 * 
 * Este repositorio es CRITICO para la gestion de detalles de pedidos ya que
 * incluye consultas optimizadas para gestion de detalles de pedidos, analisis
 * de productos y estadisticas de ventas. Proporciona metodos para controlar
 * los items individuales de cada pedido y analizar el rendimiento del menu.
 * 
 * Caracteristicas principales:
 * - Metodos automaticos de Spring Data JPA
 * - Consultas personalizadas con @Query (JPQL y SQL nativo)
 * - Gestion de detalles de pedidos con relaciones
 * - Analisis de productos mas pedidos
 * - Estadisticas de ventas por plato y tipo
 * - Consultas de instrucciones especiales
 * - Validaciones de reglas de negocio
 * - Consultas de performance con proyecciones
 * - Analisis de popularidad y tendencias
 * 
 * Uso: Se utiliza en servicios para operaciones de gestion de detalles de pedidos
 */
@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    
    // ==================== METODOS AUTOMATICOS ====================
    
    /**
     * Busca detalles por pedido
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param orderId ID del pedido
     * @return Lista de detalles del pedido especificado
     */
    List<OrderDetail> findByOrderId(Long orderId);
    
    /**
     * Busca detalles por plato
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param dishId ID del plato
     * @return Lista de detalles que incluyen el plato especificado
     */
    List<OrderDetail> findByDishId(Long dishId);
    
    /**
     * Cuenta detalles por pedido
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param orderId ID del pedido
     * @return Cantidad de detalles del pedido especificado
     */
    long countByOrderId(Long orderId);
    
    /**
     * Cuenta detalles por plato
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param dishId ID del plato
     * @return Cantidad de detalles que incluyen el plato especificado
     */
    long countByDishId(Long dishId);
    
    // ==================== CONSULTAS PERSONALIZADAS ====================
    
    /**
     * Busca detalles con informacion del plato
     * Consulta JPQL con JOIN FETCH para evitar N+1 queries
     * 
     * @param orderId ID del pedido
     * @return Lista de detalles con informacion del plato
     */
    @Query("SELECT od FROM OrderDetail od JOIN FETCH od.dish WHERE od.order.id = :orderId ORDER BY od.createdAt ASC")
    List<OrderDetail> findByOrderIdWithDish(@Param("orderId") Long orderId);
    
    /**
     * Busca detalles con informacion del pedido
     * Consulta JPQL con JOIN FETCH para evitar N+1 queries
     * 
     * @param dishId ID del plato
     * @return Lista de detalles con informacion del pedido
     */
    @Query("SELECT od FROM OrderDetail od JOIN FETCH od.order WHERE od.dish.id = :dishId ORDER BY od.createdAt DESC")
    List<OrderDetail> findByDishIdWithOrder(@Param("dishId") Long dishId);
    
    /**
     * Busca detalles por pedido con informacion completa
     * Consulta JPQL con JOIN FETCH multiple para obtener todas las relaciones
     * 
     * @param orderId ID del pedido
     * @return Lista de detalles con informacion completa
     */
    @Query("SELECT od FROM OrderDetail od JOIN FETCH od.dish JOIN FETCH od.order WHERE od.order.id = :orderId ORDER BY od.createdAt ASC")
    List<OrderDetail> findByOrderIdWithCompleteInfo(@Param("orderId") Long orderId);
    
    /**
     * Busca detalles con instrucciones especiales
     */
    @Query("SELECT od FROM OrderDetail od WHERE od.specialInstructions IS NOT NULL AND od.specialInstructions != '' ORDER BY od.createdAt DESC")
    List<OrderDetail> findDetailsWithSpecialInstructions();
    
    /**
     * Busca detalles por cantidad
     */
    @Query("SELECT od FROM OrderDetail od WHERE od.quantity = :quantity ORDER BY od.createdAt DESC")
    List<OrderDetail> findByQuantity(@Param("quantity") Integer quantity);
    
    /**
     * Busca detalles por cantidad mayor o igual
     */
    @Query("SELECT od FROM OrderDetail od WHERE od.quantity >= :minQuantity ORDER BY od.createdAt DESC")
    List<OrderDetail> findByQuantityGreaterThanEqual(@Param("minQuantity") Integer minQuantity);
    
    /**
     * Busca detalles por subtotal
     */
    @Query("SELECT od FROM OrderDetail od WHERE od.subtotal BETWEEN :minSubtotal AND :maxSubtotal ORDER BY od.subtotal DESC")
    List<OrderDetail> findBySubtotalRange(
        @Param("minSubtotal") java.math.BigDecimal minSubtotal,
        @Param("maxSubtotal") java.math.BigDecimal maxSubtotal
    );
    
    // ==================== CONSULTAS DE ESTADÍSTICAS ====================
    
    /**
     * Obtiene estadísticas de platos más pedidos
     */
    @Query("SELECT od.dish.name, od.dish.type, COUNT(od) as orderCount, SUM(od.quantity) as totalQuantity, SUM(od.subtotal) as totalRevenue FROM OrderDetail od GROUP BY od.dish.id, od.dish.name, od.dish.type ORDER BY orderCount DESC")
    List<Object[]> getMostOrderedDishes();
    
    /**
     * Obtiene estadísticas de platos por tipo
     */
    @Query("SELECT od.dish.type, COUNT(od) as orderCount, SUM(od.quantity) as totalQuantity, SUM(od.subtotal) as totalRevenue FROM OrderDetail od GROUP BY od.dish.type ORDER BY orderCount DESC")
    List<Object[]> getDishStatisticsByType();
    
    /**
     * Obtiene estadísticas de platos por cantidad
     */
    @Query("SELECT od.quantity, COUNT(od) as count FROM OrderDetail od GROUP BY od.quantity ORDER BY od.quantity")
    List<Object[]> getOrderDetailStatisticsByQuantity();
    
    /**
     * Obtiene estadísticas de platos por subtotal
     */
    @Query(value = "SELECT " +
                   "CASE " +
                   "WHEN subtotal < 5 THEN '0-5' " +
                   "WHEN subtotal < 10 THEN '5-10' " +
                   "WHEN subtotal < 20 THEN '10-20' " +
                   "ELSE '20+' " +
                   "END as subtotal_range, " +
                   "COUNT(*) as count " +
                   "FROM order_details GROUP BY subtotal_range", nativeQuery = true)
    List<Object[]> getOrderDetailStatisticsBySubtotal();
    
    /**
     * Obtiene estadísticas de platos por día
     */
    @Query(value = "SELECT DATE(od.created_at) as date, COUNT(od) as count, SUM(od.subtotal) as total_revenue FROM order_details od GROUP BY DATE(od.created_at) ORDER BY date DESC", nativeQuery = true)
    List<Object[]> getOrderDetailStatisticsByDay();
    
    /**
     * Obtiene estadísticas de platos por mes
     */
    @Query(value = "SELECT DATE_FORMAT(od.created_at, '%Y-%m') as month, COUNT(od) as count, SUM(od.subtotal) as total_revenue FROM order_details od GROUP BY DATE_FORMAT(od.created_at, '%Y-%m') ORDER BY month DESC", nativeQuery = true)
    List<Object[]> getOrderDetailStatisticsByMonth();
    
    /**
     * Cuenta detalles con instrucciones especiales
     */
    @Query("SELECT COUNT(od) FROM OrderDetail od WHERE od.specialInstructions IS NOT NULL AND od.specialInstructions != ''")
    long countDetailsWithSpecialInstructions();
    
    /**
     * Obtiene el total de ingresos por detalles
     */
    @Query("SELECT SUM(od.subtotal) FROM OrderDetail od")
    java.math.BigDecimal getTotalRevenueFromDetails();
    
    /**
     * Obtiene el total de ingresos por detalles en un rango de fechas
     */
    @Query("SELECT SUM(od.subtotal) FROM OrderDetail od WHERE od.createdAt BETWEEN :startDate AND :endDate")
    java.math.BigDecimal getTotalRevenueFromDetailsByDateRange(
        @Param("startDate") java.time.LocalDateTime startDate,
        @Param("endDate") java.time.LocalDateTime endDate
    );
    
    // ==================== CONSULTAS DE VALIDACIÓN ====================
    
    /**
     * Verifica si un plato está en pedidos activos
     */
    @Query("SELECT COUNT(od) > 0 FROM OrderDetail od JOIN od.order o WHERE od.dish.id = :dishId AND o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    boolean isDishInActiveOrders(@Param("dishId") Long dishId);
    
    /**
     * Verifica si un pedido tiene detalles
     */
    @Query("SELECT COUNT(od) > 0 FROM OrderDetail od WHERE od.order.id = :orderId")
    boolean hasOrderDetails(@Param("orderId") Long orderId);
    
    /**
     * Verifica si un plato ha sido pedido
     */
    @Query("SELECT COUNT(od) > 0 FROM OrderDetail od WHERE od.dish.id = :dishId")
    boolean hasDishBeenOrdered(@Param("dishId") Long dishId);
    
    // ==================== CONSULTAS DE PERFORMANCE ====================
    
    /**
     * Busca detalles con información básica
     */
    @Query("SELECT od.id, od.quantity, od.subtotal, d.name, d.type FROM OrderDetail od JOIN od.dish d WHERE od.order.id = :orderId ORDER BY od.createdAt ASC")
    List<Object[]> findOrderDetailsBasicInfo(@Param("orderId") Long orderId);
    
    /**
     * Busca detalles por plato con información básica
     */
    @Query("SELECT od.id, od.quantity, od.subtotal, o.id, o.status FROM OrderDetail od JOIN od.order o WHERE od.dish.id = :dishId ORDER BY od.createdAt DESC")
    List<Object[]> findOrderDetailsByDishBasicInfo(@Param("dishId") Long dishId);
    
    /**
     * Busca detalles con información de popularidad
     */
    @Query("SELECT d.id, d.name, d.type, COUNT(od) as orderCount, SUM(od.quantity) as totalQuantity FROM OrderDetail od JOIN od.dish d GROUP BY d.id, d.name, d.type ORDER BY orderCount DESC")
    List<Object[]> findOrderDetailsWithPopularityInfo();
}
