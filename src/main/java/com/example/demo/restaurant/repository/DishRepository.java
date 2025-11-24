package com.example.demo.restaurant.repository;

import com.example.demo.restaurant.entity.Dish;
import com.example.demo.restaurant.enums.DishType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Dish
 * 
 * Este repositorio es CRITICO para la gestion del menu del restaurante ya que
 * incluye consultas optimizadas para gestion del menu, busquedas por tipo y
 * disponibilidad. Proporciona metodos para controlar el inventario de platos
 * y optimizar la experiencia del cliente.
 * 
 * Caracteristicas principales:
 * - Metodos automaticos de Spring Data JPA
 * - Consultas personalizadas con @Query (JPQL y SQL nativo)
 * - Gestion de disponibilidad de platos
 * - Busquedas por tipo, precio, ingredientes y alergenos
 * - Consultas de popularidad y estadisticas
 * - Validaciones de reglas de negocio
 * - Consultas de performance con proyecciones
 * - Filtros nutricionales y de preparacion
 * 
 * Uso: Se utiliza en servicios para operaciones de gestion del menu
 */
@Repository
public interface DishRepository extends JpaRepository<Dish, Long> {
    
    // ==================== METODOS AUTOMATICOS ====================
    
    /**
     * Busca plato por nombre (unico)
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param name Nombre del plato a buscar
     * @return Optional con el plato encontrado o vacio
     */
    Optional<Dish> findByName(String name);
    
    /**
     * Verifica si existe un plato con el nombre dado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param name Nombre del plato a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByName(String name);
    
    /**
     * Busca platos por tipo
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param type Tipo de plato a buscar
     * @return Lista de platos del tipo especificado
     */
    List<Dish> findByType(DishType type);
    
    /**
     * Busca platos por disponibilidad
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param isAvailable Estado de disponibilidad
     * @return Lista de platos con el estado especificado
     */
    List<Dish> findByIsAvailable(Boolean isAvailable);
    
    /**
     * Busca platos por tipo y disponibilidad
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param type Tipo de plato a buscar
     * @param isAvailable Estado de disponibilidad
     * @return Lista de platos del tipo y estado especificados
     */
    List<Dish> findByTypeAndIsAvailable(DishType type, Boolean isAvailable);
    
    /**
     * Cuenta platos por tipo
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param type Tipo de plato a contar
     * @return Cantidad de platos del tipo especificado
     */
    long countByType(DishType type);
    
    /**
     * Cuenta platos disponibles
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param isAvailable Estado de disponibilidad
     * @return Cantidad de platos con el estado especificado
     */
    long countByIsAvailable(Boolean isAvailable);
    
    // ==================== CONSULTAS PERSONALIZADAS ====================
    
    /**
     * Busca platos disponibles
     */
    @Query("SELECT d FROM Dish d WHERE d.isAvailable = true ORDER BY d.type, d.name")
    List<Dish> findAvailableDishes();
    
    /**
     * Busca platos no disponibles
     */
    @Query("SELECT d FROM Dish d WHERE d.isAvailable = false ORDER BY d.name")
    List<Dish> findUnavailableDishes();
    
    /**
     * Busca platos por tipo y disponibles
     */
    @Query("SELECT d FROM Dish d WHERE d.type = :type AND d.isAvailable = true ORDER BY d.name")
    List<Dish> findAvailableDishesByType(@Param("type") DishType type);
    
    /**
     * Busca platos por rango de precio
     */
    @Query("SELECT d FROM Dish d WHERE d.price BETWEEN :minPrice AND :maxPrice AND d.isAvailable = true ORDER BY d.price")
    List<Dish> findDishesByPriceRange(
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice
    );
    
    /**
     * Busca platos por tiempo de preparación
     */
    @Query("SELECT d FROM Dish d WHERE d.preparationTimeMinutes <= :maxTime AND d.isAvailable = true ORDER BY d.preparationTimeMinutes")
    List<Dish> findDishesByMaxPreparationTime(@Param("maxTime") Integer maxTime);
    
    /**
     * Busca platos por nombre (búsqueda parcial)
     */
    @Query("SELECT d FROM Dish d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) AND d.isAvailable = true ORDER BY d.name")
    List<Dish> findDishesByNameContaining(@Param("name") String name);
    
    /**
     * Busca platos por ingredientes
     */
    @Query("SELECT d FROM Dish d WHERE LOWER(d.ingredients) LIKE LOWER(CONCAT('%', :ingredient, '%')) AND d.isAvailable = true ORDER BY d.name")
    List<Dish> findDishesByIngredient(@Param("ingredient") String ingredient);
    
    /**
     * Busca platos por alérgenos
     */
    @Query("SELECT d FROM Dish d WHERE LOWER(d.allergens) LIKE LOWER(CONCAT('%', :allergen, '%')) AND d.isAvailable = true ORDER BY d.name")
    List<Dish> findDishesByAllergen(@Param("allergen") String allergen);
    
    /**
     * Busca platos sin alérgenos específicos
     */
    @Query("SELECT d FROM Dish d WHERE (d.allergens IS NULL OR LOWER(d.allergens) NOT LIKE LOWER(CONCAT('%', :allergen, '%'))) AND d.isAvailable = true ORDER BY d.name")
    List<Dish> findDishesWithoutAllergen(@Param("allergen") String allergen);
    
    /**
     * Busca platos por rango de calorías
     */
    @Query("SELECT d FROM Dish d WHERE d.calories BETWEEN :minCalories AND :maxCalories AND d.isAvailable = true ORDER BY d.calories")
    List<Dish> findDishesByCalorieRange(
        @Param("minCalories") Integer minCalories,
        @Param("maxCalories") Integer maxCalories
    );
    
    /**
     * Busca platos más populares (más pedidos)
     */
    @Query("SELECT d FROM Dish d JOIN d.orderDetails od GROUP BY d.id ORDER BY COUNT(od.id) DESC")
    List<Dish> findMostPopularDishes(Pageable pageable);
    
    /**
     * Busca platos menos populares
     */
    @Query("SELECT d FROM Dish d LEFT JOIN d.orderDetails od GROUP BY d.id ORDER BY COUNT(od.id) ASC")
    List<Dish> findLeastPopularDishes(Pageable pageable);
    
    // ==================== CONSULTAS DE ESTADÍSTICAS ====================
    
    /**
     * Obtiene estadísticas de platos por tipo
     */
    @Query(value = "SELECT type, COUNT(*) as count FROM dishes WHERE is_available = true GROUP BY type", nativeQuery = true)
    List<Object[]> getDishStatisticsByType();
    
    /**
     * Obtiene estadísticas de platos por rango de precio
     */
    @Query(value = "SELECT " +
                   "CASE " +
                   "WHEN price < 10 THEN '0-10' " +
                   "WHEN price < 20 THEN '10-20' " +
                   "WHEN price < 30 THEN '20-30' " +
                   "ELSE '30+' " +
                   "END as price_range, " +
                   "COUNT(*) as count " +
                   "FROM dishes WHERE is_available = true GROUP BY price_range", nativeQuery = true)
    List<Object[]> getDishStatisticsByPriceRange();
    
    /**
     * Obtiene estadísticas de platos por tiempo de preparación
     */
    @Query(value = "SELECT " +
                   "CASE " +
                   "WHEN preparation_time_minutes <= 5 THEN '0-5 min' " +
                   "WHEN preparation_time_minutes <= 15 THEN '5-15 min' " +
                   "WHEN preparation_time_minutes <= 30 THEN '15-30 min' " +
                   "ELSE '30+ min' " +
                   "END as prep_time, " +
                   "COUNT(*) as count " +
                   "FROM dishes WHERE is_available = true GROUP BY prep_time", nativeQuery = true)
    List<Object[]> getDishStatisticsByPreparationTime();
    
    /**
     * Cuenta platos disponibles por tipo
     */
    @Query("SELECT COUNT(d) FROM Dish d WHERE d.type = :type AND d.isAvailable = true")
    long countAvailableDishesByType(@Param("type") DishType type);
    
    /**
     * Obtiene el precio promedio por tipo de plato
     */
    @Query("SELECT d.type, AVG(d.price) FROM Dish d WHERE d.isAvailable = true GROUP BY d.type")
    List<Object[]> getAveragePriceByType();
    
    /**
     * Obtiene el tiempo de preparación promedio por tipo
     */
    @Query("SELECT d.type, AVG(d.preparationTimeMinutes) FROM Dish d WHERE d.isAvailable = true GROUP BY d.type")
    List<Object[]> getAveragePreparationTimeByType();
    
    // ==================== CONSULTAS DE VALIDACIÓN ====================
    
    /**
     * Verifica si un nombre de plato está disponible
     */
    @Query("SELECT COUNT(d) = 0 FROM Dish d WHERE d.name = :name AND (:dishId IS NULL OR d.id != :dishId)")
    boolean isDishNameAvailable(@Param("name") String name, @Param("dishId") Long dishId);
    
    /**
     * Verifica si un plato puede ser eliminado (no tiene pedidos)
     */
    @Query("SELECT COUNT(od) = 0 FROM OrderDetail od WHERE od.dish.id = :dishId")
    boolean canDishBeDeleted(@Param("dishId") Long dishId);
    
    /**
     * Verifica si un plato está siendo usado en pedidos activos
     */
    @Query("SELECT COUNT(od) > 0 FROM OrderDetail od JOIN od.order o WHERE od.dish.id = :dishId AND o.status NOT IN ('ENTREGADO', 'CANCELADO')")
    boolean isDishInActiveOrders(@Param("dishId") Long dishId);
    
    // ==================== CONSULTAS DE PERFORMANCE ====================
    
    /**
     * Busca platos con solo información básica
     */
    @Query("SELECT d.id, d.name, d.type, d.price, d.isAvailable FROM Dish d ORDER BY d.type, d.name")
    List<Object[]> findDishesBasicInfo();
    
    /**
     * Busca platos disponibles con información básica
     */
    @Query("SELECT d.id, d.name, d.type, d.price FROM Dish d WHERE d.isAvailable = true ORDER BY d.type, d.name")
    List<Object[]> findAvailableDishesBasicInfo();
    
    /**
     * Busca platos por tipo con información básica
     */
    @Query("SELECT d.id, d.name, d.price, d.preparationTimeMinutes FROM Dish d WHERE d.type = :type AND d.isAvailable = true ORDER BY d.name")
    List<Object[]> findDishesByTypeBasicInfo(@Param("type") DishType type);
    
    /**
     * Busca platos con información de popularidad
     */
    @Query("SELECT d.id, d.name, d.type, d.price, COUNT(od.id) as orderCount FROM Dish d LEFT JOIN d.orderDetails od GROUP BY d.id ORDER BY orderCount DESC")
    List<Object[]> findDishesWithPopularityInfo();
}
