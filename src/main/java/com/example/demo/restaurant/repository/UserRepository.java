package com.example.demo.restaurant.repository;

import com.example.demo.restaurant.entity.User;
import com.example.demo.restaurant.enums.UserRole;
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
 * Repositorio para la entidad User
 * 
 * Este repositorio es CRITICO para la gestion de usuarios ya que incluye
 * consultas optimizadas para autenticacion, gestion de usuarios y
 * estadisticas del sistema. Proporciona metodos automaticos y consultas
 * personalizadas para diferentes casos de uso.
 * 
 * Caracteristicas principales:
 * - Metodos automaticos de Spring Data JPA
 * - Consultas personalizadas con @Query (JPQL y SQL nativo)
 * - Consultas optimizadas para autenticacion
 * - Gestion de meseros y mesas asignadas
 * - Estadisticas y reportes del sistema
 * - Validaciones de disponibilidad de datos
 * - Consultas de performance con proyecciones
 * - Paginacion para consultas grandes
 * 
 * Uso: Se utiliza en servicios para operaciones de base de datos de usuarios
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // ==================== METODOS AUTOMATICOS ====================
    
    /**
     * Busca usuario por email (unico)
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param email Email del usuario a buscar
     * @return Optional con el usuario encontrado o vacio
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Busca usuario por nombre de usuario (unico)
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param username Nombre de usuario a buscar
     * @return Optional con el usuario encontrado o vacio
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Verifica si existe un usuario con el email dado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param email Email a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByEmail(String email);
    
    /**
     * Verifica si existe un usuario con el nombre de usuario dado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param username Nombre de usuario a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByUsername(String username);
    
    /**
     * Busca usuarios por rol
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param role Rol de usuario a buscar
     * @return Lista de usuarios con el rol especificado
     */
    List<User> findByRole(UserRole role);
    
    /**
     * Busca usuarios activos por rol
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param role Rol de usuario a buscar
     * @param isActive Estado de activacion
     * @return Lista de usuarios activos con el rol especificado
     */
    List<User> findByRoleAndIsActive(UserRole role, Boolean isActive);
    
    /**
     * Cuenta usuarios por rol
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param role Rol de usuario a contar
     * @return Cantidad de usuarios con el rol especificado
     */
    long countByRole(UserRole role);
    
    /**
     * Cuenta usuarios activos por rol
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param role Rol de usuario a contar
     * @param isActive Estado de activacion
     * @return Cantidad de usuarios activos con el rol especificado
     */
    long countByRoleAndIsActive(UserRole role, Boolean isActive);
    
    // ==================== CONSULTAS PERSONALIZADAS ====================
    
    /**
     * Busca usuarios activos por rol con paginacion
     * Consulta JPQL optimizada para paginacion
     * 
     * @param role Rol de usuario a buscar
     * @param pageable Configuracion de paginacion
     * @return Page con usuarios activos del rol especificado
     */
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.isActive = true")
    Page<User> findActiveUsersByRole(@Param("role") UserRole role, Pageable pageable);
    
    /**
     * Busca meseros que tienen mesas asignadas
     * Consulta JPQL con JOIN para obtener meseros con mesas
     * 
     * @return Lista de meseros activos con mesas asignadas
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.assignedTables t WHERE u.role = 'MESERO' AND u.isActive = true")
    List<User> findActiveWaitersWithAssignedTables();
    
    /**
     * Busca mesero asignado a una mesa especifica
     * Consulta JPQL con JOIN para encontrar el mesero de una mesa
     * 
     * @param tableId ID de la mesa
     * @return Optional con el mesero asignado a la mesa
     */
    @Query("SELECT u FROM User u JOIN u.assignedTables t WHERE t.id = :tableId AND u.role = 'MESERO'")
    Optional<User> findWaiterByTableId(@Param("tableId") Long tableId);
    
    /**
     * Busca usuarios creados en un rango de fechas
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findUsersCreatedBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Busca usuarios por nombre completo (búsqueda parcial)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findUsersByFullNameContaining(@Param("name") String name);
    
    /**
     * Busca usuarios por teléfono
     */
    @Query("SELECT u FROM User u WHERE u.phoneNumber = :phoneNumber")
    Optional<User> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    
    /**
     * Verifica si existe un usuario con el telefono dado
     * Metodo automatico generado por Spring Data JPA
     * 
     * @param phoneNumber Telefono a verificar
     * @return true si existe, false en caso contrario
     */
    boolean existsByPhoneNumber(String phoneNumber);
    
    /**
     * Busca usuarios inactivos
     */
    @Query("SELECT u FROM User u WHERE u.isActive = false")
    List<User> findInactiveUsers();
    
    /**
     * Busca usuarios que no han sido actualizados en X días
     */
    @Query("SELECT u FROM User u WHERE u.updatedAt < :date")
    List<User> findUsersNotUpdatedSince(@Param("date") LocalDateTime date);
    
    // ==================== CONSULTAS DE ESTADÍSTICAS ====================
    
    /**
     * Obtiene estadísticas de usuarios por rol
     */
    @Query(value = "SELECT role, COUNT(*) as count FROM users WHERE is_active = true GROUP BY role", nativeQuery = true)
    List<Object[]> getUserStatisticsByRole();
    
    /**
     * Obtiene estadísticas de usuarios por mes
     */
    @Query(value = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, COUNT(*) as count FROM users GROUP BY DATE_FORMAT(created_at, '%Y-%m') ORDER BY month DESC", nativeQuery = true)
    List<Object[]> getUserStatisticsByMonth();
    
    /**
     * Cuenta usuarios activos totales
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true")
    long countActiveUsers();
    
    /**
     * Cuenta usuarios inactivos totales
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = false")
    long countInactiveUsers();
    
    // ==================== CONSULTAS DE VALIDACIÓN ====================
    
    /**
     * Verifica si un email está disponible (no existe o pertenece al usuario actual)
     */
    @Query("SELECT COUNT(u) = 0 FROM User u WHERE u.email = :email AND (:userId IS NULL OR u.id != :userId)")
    boolean isEmailAvailable(@Param("email") String email, @Param("userId") Long userId);
    
    /**
     * Verifica si un nombre de usuario está disponible
     */
    @Query("SELECT COUNT(u) = 0 FROM User u WHERE u.username = :username AND (:userId IS NULL OR u.id != :userId)")
    boolean isUsernameAvailable(@Param("username") String username, @Param("userId") Long userId);
    
    /**
     * Verifica si un teléfono está disponible
     */
    @Query("SELECT COUNT(u) = 0 FROM User u WHERE u.phoneNumber = :phoneNumber AND (:userId IS NULL OR u.id != :userId)")
    boolean isPhoneNumberAvailable(@Param("phoneNumber") String phoneNumber, @Param("userId") Long userId);
    
    // ==================== CONSULTAS DE PERFORMANCE ====================
    
    /**
     * Busca usuarios con solo campos básicos (proyección)
     */
    @Query("SELECT u.id, u.username, u.email, u.fullName, u.role FROM User u WHERE u.isActive = true")
    List<Object[]> findActiveUsersBasicInfo();
    
    /**
     * Busca usuarios por rol con solo campos necesarios
     */
    @Query("SELECT u.id, u.username, u.fullName FROM User u WHERE u.role = :role AND u.isActive = true")
    List<Object[]> findUsersByRoleBasicInfo(@Param("role") UserRole role);
}
