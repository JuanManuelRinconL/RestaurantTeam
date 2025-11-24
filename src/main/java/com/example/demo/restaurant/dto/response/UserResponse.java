package com.example.demo.restaurant.dto.response;

import com.example.demo.restaurant.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO de respuesta para usuarios
 * 
 * Esta clase es CRITICA para la seguridad ya que NO incluye informacion
 * sensible como contraseñas. Proporciona solo los datos necesarios
 * para el frontend, manteniendo la privacidad y seguridad del usuario.
 * 
 * Caracteristicas principales:
 * - Excluye informacion sensible (contraseñas, tokens)
 * - Incluye solo datos necesarios para el frontend
 * - Metodos de conveniencia para verificacion de roles
 * - Informacion de estado del usuario
 * - Timestamps de creacion y actualizacion
 * - Formato seguro para transferencia de datos
 * 
 * Uso: Se utiliza en respuestas de endpoints que devuelven informacion de usuarios
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    
    // Identificador unico del usuario
    private Long id;
    
    // Nombre de usuario (no sensible)
    private String username;
    
    // Email del usuario (no sensible)
    private String email;
    
    // Nombre completo del usuario
    private String fullName;
    
    // Rol del usuario en el sistema
    private UserRole role;
    
    // Numero de telefono del usuario
    private String phoneNumber;
    
    // Estado de activacion del usuario
    private Boolean isActive;
    
    // Timestamp de creacion del usuario
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion
    private LocalDateTime updatedAt;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Obtiene el nombre descriptivo del rol para mostrar en el frontend
     * 
     * @return Descripcion del rol o null si no hay rol
     */
    public String getRoleDisplayName() {
        return role != null ? role.getDescription() : null;
    }
    
    /**
     * Verifica si el usuario es un cliente
     * 
     * @return true si es cliente, false en caso contrario
     */
    public boolean isClient() {
        return role == UserRole.CLIENTE;
    }
    
    /**
     * Verifica si el usuario es un mesero
     * 
     * @return true si es mesero, false en caso contrario
     */
    public boolean isWaiter() {
        return role == UserRole.MESERO;
    }
    
    /**
     * Verifica si el usuario es un chef
     * 
     * @return true si es chef, false en caso contrario
     */
    public boolean isChef() {
        return role == UserRole.CHEF;
    }
    
    /**
     * Verifica si el usuario es un administrador
     * 
     * @return true si es admin, false en caso contrario
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}
