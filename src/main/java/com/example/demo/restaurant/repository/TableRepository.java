package com.example.demo.restaurant.repository;

import com.example.demo.restaurant.entity.RestaurantTable;
import com.example.demo.restaurant.enums.TableStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad RestaurantTable
 * 
 * Este repositorio es CRITICO para la gestion de mesas del restaurante ya que
 * incluye consultas optimizadas para gestion de mesas, disponibilidad y
 * asignacion de meseros. Proporciona metodos para controlar el estado de las
 * mesas y optimizar la operacion del restaurante.
 * 
 * Caracteristicas principales:
 * - Metodos automaticos de Spring Data JPA
 * - Consultas personalizadas con @Query (JPQL y SQL nativo)
 * - Gestion de estados de mesa (disponible, ocupada, reservada, mantenimiento)
 * - Asignacion y gestion de meseros
 * - Consultas de disponibilidad y capacidad
 * - Estadisticas del restaurante
 * - Validaciones de reglas de negocio
 * - Consultas de performance con proyecciones
 * 
 * Uso: Se utiliza en servicios para operaciones de gestion de mesas
 */
@Repository
public interface TableRepository extends JpaRepository<RestaurantTable, Long> {
    
    // ==================== METODOS AUTOMATICOS ====================
    
    /**
     * Busca mesa por numero (unico)
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param tableNumber Numero de mesa a buscar
     * @return Optional con la mesa encontrada o vacio
     */
    Optional<RestaurantTable> findByTableNumber(Integer tableNumber);
    
    /**
     * Verifica si existe una mesa con el numero dado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param tableNumber Numero de mesa a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByTableNumber(Integer tableNumber);
    
    /**
     * Busca mesas por estado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param status Estado de mesa a buscar
     * @return Lista de mesas con el estado especificado
     */
    List<RestaurantTable> findByStatus(TableStatus status);
    
    /**
     * Busca mesas por capacidad exacta
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param capacity Capacidad exacta a buscar
     * @return Lista de mesas con la capacidad especificada
     */
    List<RestaurantTable> findByCapacity(Integer capacity);
    
    /**
     * Busca mesas por capacidad mayor o igual
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param capacity Capacidad minima a buscar
     * @return Lista de mesas con capacidad mayor o igual
     */
    List<RestaurantTable> findByCapacityGreaterThanEqual(Integer capacity);
    
    /**
     * Cuenta mesas por estado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param status Estado de mesa a contar
     * @return Cantidad de mesas con el estado especificado
     */
    long countByStatus(TableStatus status);
    
    // ==================== CONSULTAS PERSONALIZADAS ====================
    
    /**
     * Busca mesas disponibles
     * Consulta JPQL para obtener mesas en estado DISPONIBLE
     * 
     * @return Lista de mesas disponibles ordenadas por numero
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.status = 'DISPONIBLE' ORDER BY t.tableNumber")
    List<RestaurantTable> findAvailableTables();
    
    /**
     * Busca mesas disponibles (alias para compatibilidad)
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.status = 'DISPONIBLE' ORDER BY t.tableNumber")
    List<RestaurantTable> findAvailableRestaurantTables();
    
    /**
     * Busca mesas ocupadas
     * Consulta JPQL para obtener mesas en estado OCUPADA
     * 
     * @return Lista de mesas ocupadas ordenadas por numero
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.status = 'OCUPADA' ORDER BY t.tableNumber")
    List<RestaurantTable> findOccupiedTables();
    
    /**
     * Busca mesas reservadas
     * Consulta JPQL para obtener mesas en estado RESERVADA
     * 
     * @return Lista de mesas reservadas ordenadas por numero
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.status = 'RESERVADA' ORDER BY t.tableNumber")
    List<RestaurantTable> findReservedTables();
    
    /**
     * Busca mesas en mantenimiento
     * Consulta JPQL para obtener mesas en estado MANTENIMIENTO
     * 
     * @return Lista de mesas en mantenimiento ordenadas por numero
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.status = 'MANTENIMIENTO' ORDER BY t.tableNumber")
    List<RestaurantTable> findMaintenanceTables();
    
    /**
     * Busca mesas disponibles con capacidad específica
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.status = 'DISPONIBLE' AND t.capacity >= :capacity ORDER BY t.capacity, t.tableNumber")
    List<RestaurantTable> findAvailableTablesWithCapacity(@Param("capacity") Integer capacity);
    
    /**
     * Busca mesas disponibles con capacidad específica (alias para compatibilidad)
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.status = 'DISPONIBLE' AND t.capacity >= :capacity ORDER BY t.capacity, t.tableNumber")
    List<RestaurantTable> findAvailableRestaurantTablesWithCapacity(@Param("capacity") Integer capacity);
    
    /**
     * Busca mesas asignadas a un mesero específico
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.assignedWaiter.id = :waiterId")
    List<RestaurantTable> findTablesByWaiterId(@Param("waiterId") Long waiterId);
    
    /**
     * Busca mesas asignadas a un mesero específico (alias para compatibilidad)
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.assignedWaiter.id = :waiterId")
    List<RestaurantTable> findRestaurantTablesByWaiterId(@Param("waiterId") Long waiterId);
    
    /**
     * Busca mesas sin mesero asignado
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.assignedWaiter IS NULL")
    List<RestaurantTable> findTablesWithoutWaiter();
    
    /**
     * Busca mesas sin mesero asignado (alias para compatibilidad)
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.assignedWaiter IS NULL")
    List<RestaurantTable> findRestaurantTablesWithoutWaiter();
    
    /**
     * Busca mesa con pedido activo
     */
    @Query("SELECT t FROM RestaurantTable t JOIN t.orders o WHERE t.id = :tableId AND o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    Optional<RestaurantTable> findTableWithActiveOrder(@Param("tableId") Long tableId);
    
    /**
     * Busca mesas con pedidos activos
     */
    @Query("SELECT DISTINCT t FROM RestaurantTable t JOIN t.orders o WHERE o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    List<RestaurantTable> findTablesWithActiveOrders();
    
    /**
     * Busca mesas por ubicación
     */
    @Query("SELECT t FROM RestaurantTable t WHERE LOWER(t.locationDescription) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<RestaurantTable> findTablesByLocation(@Param("location") String location);
    
    /**
     * Busca mesas por rango de capacidad
     */
    @Query("SELECT t FROM RestaurantTable t WHERE t.capacity BETWEEN :minCapacity AND :maxCapacity ORDER BY t.capacity")
    List<RestaurantTable> findTablesByCapacityRange(
        @Param("minCapacity") Integer minCapacity,
        @Param("maxCapacity") Integer maxCapacity
    );
    
    // ==================== CONSULTAS DE ESTADÍSTICAS ====================
    
    /**
     * Obtiene estadísticas de mesas por estado
     */
    @Query(value = "SELECT status, COUNT(*) as count FROM tables GROUP BY status", nativeQuery = true)
    List<Object[]> getTableStatisticsByStatus();
    
    /**
     * Obtiene estadísticas de mesas por capacidad
     */
    @Query(value = "SELECT capacity, COUNT(*) as count FROM tables GROUP BY capacity ORDER BY capacity", nativeQuery = true)
    List<Object[]> getTableStatisticsByCapacity();
    
    /**
     * Cuenta mesas disponibles
     */
    @Query("SELECT COUNT(t) FROM RestaurantTable t WHERE t.status = 'DISPONIBLE'")
    long countAvailableTables();
    
    /**
     * Cuenta mesas ocupadas
     */
    @Query("SELECT COUNT(t) FROM RestaurantTable t WHERE t.status = 'OCUPADA'")
    long countOccupiedTables();
    
    /**
     * Cuenta mesas reservadas
     */
    @Query("SELECT COUNT(t) FROM RestaurantTable t WHERE t.status = 'RESERVADA'")
    long countReservedTables();
    
    /**
     * Cuenta mesas en mantenimiento
     */
    @Query("SELECT COUNT(t) FROM RestaurantTable t WHERE t.status = 'MANTENIMIENTO'")
    long countMaintenanceTables();
    
    /**
     * Obtiene la capacidad total del restaurante
     */
    @Query("SELECT SUM(t.capacity) FROM RestaurantTable t WHERE t.status != 'MANTENIMIENTO'")
    Long getTotalRestaurantCapacity();
    
    /**
     * Obtiene la capacidad ocupada actual
     */
    @Query("SELECT SUM(t.capacity) FROM RestaurantTable t WHERE t.status = 'OCUPADA'")
    Long getCurrentOccupiedCapacity();
    
    // ==================== CONSULTAS DE VALIDACIÓN ====================
    
    /**
     * Verifica si un número de mesa está disponible
     */
    @Query("SELECT COUNT(t) = 0 FROM RestaurantTable t WHERE t.tableNumber = :tableNumber AND (:tableId IS NULL OR t.id != :tableId)")
    boolean isTableNumberAvailable(@Param("tableNumber") Integer tableNumber, @Param("tableId") Long tableId);
    
    /**
     * Verifica si una mesa puede ser ocupada
     */
    @Query("SELECT t.status = 'DISPONIBLE' FROM RestaurantTable t WHERE t.id = :tableId")
    boolean canTableBeOccupied(@Param("tableId") Long tableId);
    
    /**
     * Verifica si una mesa puede ser liberada
     */
    @Query("SELECT t.status IN ('OCUPADA', 'RESERVADA') FROM RestaurantTable t WHERE t.id = :tableId")
    boolean canTableBeFreed(@Param("tableId") Long tableId);
    
    /**
     * Verifica si una mesa puede ser ocupada (alias para compatibilidad)
     */
    @Query("SELECT t.status = 'DISPONIBLE' FROM RestaurantTable t WHERE t.id = :tableId")
    boolean canRestaurantTableBeOccupied(@Param("tableId") Long tableId);
    
    /**
     * Verifica si una mesa puede ser liberada (alias para compatibilidad)
     */
    @Query("SELECT t.status IN ('OCUPADA', 'RESERVADA') FROM RestaurantTable t WHERE t.id = :tableId")
    boolean canRestaurantTableBeFreed(@Param("tableId") Long tableId);
    
    // ==================== CONSULTAS DE PERFORMANCE ====================
    
    /**
     * Busca mesas con solo información básica
     */
    @Query("SELECT t.id, t.tableNumber, t.status, t.capacity FROM RestaurantTable t ORDER BY t.tableNumber")
    List<Object[]> findTablesBasicInfo();
    
    /**
     * Busca mesas disponibles con información básica
     */
    @Query("SELECT t.id, t.tableNumber, t.capacity FROM RestaurantTable t WHERE t.status = 'DISPONIBLE' ORDER BY t.capacity, t.tableNumber")
    List<Object[]> findAvailableTablesBasicInfo();
    
    /**
     * Busca mesas con información del mesero asignado
     */
    @Query("SELECT t.id, t.tableNumber, t.status, t.capacity, u.id, u.fullName FROM RestaurantTable t LEFT JOIN t.assignedWaiter u ORDER BY t.tableNumber")
    List<Object[]> findTablesWithWaiterInfo();
    
    // ==================== CONSULTAS DE ESTADÍSTICAS ====================
    
    /**
     * Obtiene estadísticas de mesas por estado
     */
    @Query("SELECT t.status, COUNT(t) FROM RestaurantTable t GROUP BY t.status ORDER BY t.status")
    List<Object[]> getRestaurantTableStatisticsByStatus();
    
    /**
     * Cuenta mesas disponibles
     */
    @Query("SELECT COUNT(t) FROM RestaurantTable t WHERE t.status = 'DISPONIBLE'")
    long countAvailableRestaurantTables();
    
    /**
     * Cuenta mesas ocupadas
     */
    @Query("SELECT COUNT(t) FROM RestaurantTable t WHERE t.status = 'OCUPADA'")
    long countOccupiedRestaurantTables();
}