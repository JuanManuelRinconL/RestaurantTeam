package com.example.demo.restaurant.dto.request;

import com.example.demo.restaurant.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para actualizar un usuario existente
 * 
 * Esta clase es CRITICA para la gestion de usuarios ya que permite
 * actualizaciones parciales de usuarios existentes. Todos los campos
 * son opcionales para permitir actualizaciones selectivas y validaciones
 * menos estrictas que en la creacion.
 * 
 * Caracteristicas principales:
 * - Todos los campos son opcionales (no @NotBlank)
 * - Validaciones de formato y longitud cuando se proporcionan
 * - Permite actualizaciones parciales (solo campos especificados)
 * - Validaciones menos estrictas que CreateUserRequest
 * - Soporte para activar/desactivar usuarios
 * - Cambio de roles y permisos
 * 
 * Uso: Se utiliza en el endpoint PUT /users/{id} para actualizar usuarios
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    
    // Nombre de usuario (opcional para actualizacion)
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    private String username;
    
    // Email del usuario (opcional para actualizacion)
    @Email(message = "El formato del email no es valido")
    @Size(max = 100, message = "El email no puede exceder 100 caracteres")
    private String email;
    
    // Nueva contraseña (opcional para actualizacion)
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    private String password;
    
    // Nombre completo (opcional para actualizacion)
    @Size(max = 100, message = "El nombre completo no puede exceder 100 caracteres")
    private String fullName;
    
    // Nuevo rol del usuario (opcional para actualizacion)
    private UserRole role;
    
    // Numero de telefono (opcional para actualizacion)
    @Size(max = 20, message = "El numero de telefono no puede exceder 20 caracteres")
    private String phoneNumber;
    
    // Estado de activacion del usuario (opcional para actualizacion)
    private Boolean isActive;
}
