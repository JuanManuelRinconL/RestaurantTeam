package com.example.demo.restaurant.entity;

import com.example.demo.restaurant.enums.UserRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Usuario - Base para todos los usuarios del sistema de restaurante
 * 
 * Esta entidad es CRITICA ya que corrige la falta de un sistema de autenticacion
 * en el MER original. Todos los roles (Cliente, Mesero, Chef, Admin) utilizan
 * esta entidad base para autenticacion y autorizacion.
 * 
 * Caracteristicas principales:
 * - Sistema de autenticacion con username/email y password
 * - Roles definidos por enum UserRole
 * - Relaciones con mesas, pedidos y otros usuarios
 * - Validaciones de integridad de datos
 * - Timestamps automaticos de creacion y actualizacion
 */
@Entity
@Table(name = "users", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "email"),      // Email unico
           @UniqueConstraint(columnNames = "username")    // Username unico
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    
    // Identificador unico del usuario (clave primaria)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Nombre de usuario unico para login
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    @Column(unique = true, nullable = false)
    private String username;
    
    // Email unico para login y comunicacion
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es valido")
    @Column(unique = true, nullable = false)
    private String email;
    
    // Contrasena encriptada para autenticacion
    @NotBlank(message = "La contrasena es obligatoria")
    @Size(min = 8, message = "La contrasena debe tener al menos 8 caracteres")
    @Column(nullable = false)
    private String password;
    
    // Nombre completo del usuario
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Column(nullable = false)
    private String fullName;
    
    // Rol del usuario en el sistema (CLIENTE, MESERO, CHEF, ADMIN)
    @NotNull(message = "El rol es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;
    
    // Numero de telefono del usuario (opcional)
    @Column(name = "phone_number")
    private String phoneNumber;
    
    // Estado activo/inactivo del usuario
    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    // Timestamp de creacion (automatico)
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion (automatico)
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ==================== RELACIONES ====================
    
    // Pedidos realizados por este usuario como cliente
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Order> clientOrders = new ArrayList<>();
    
    // Pedidos atendidos por este usuario como mesero
    @OneToMany(mappedBy = "waiter", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Order> waiterOrders = new ArrayList<>();
    
    // Mesas asignadas a este usuario como mesero
    @OneToMany(mappedBy = "assignedWaiter", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<RestaurantTable> assignedTables = new ArrayList<>();
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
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
     * Verifica si el usuario es administrador
     * 
     * @return true si es administrador, false en caso contrario
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
    
    /**
     * Verifica si el usuario puede gestionar pedidos
     * Delegado al enum UserRole para mantener consistencia
     * 
     * @return true si puede gestionar pedidos, false en caso contrario
     */
    public boolean canManageOrders() {
        return role.canManageOrders();
    }
    
    /**
     * Verifica si el usuario puede gestionar menu
     * Delegado al enum UserRole para mantener consistencia
     * 
     * @return true si puede gestionar menu, false en caso contrario
     */
    public boolean canManageMenu() {
        return role.canManageMenu();
    }
}
