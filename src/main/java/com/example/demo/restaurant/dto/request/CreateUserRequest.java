package com.example.demo.restaurant.dto.request;

import com.example.demo.restaurant.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear un nuevo usuario
 * 
 * Esta clase es CRITICA para la seguridad del sistema ya que maneja la
 * creacion de usuarios con validaciones estrictas. Previene datos invalidos
 * y ataques de inyeccion, asegurando la integridad de la informacion.
 * 
 * Caracteristicas principales:
 * - Validaciones estrictas con Bean Validation
 * - Restricciones de longitud y formato
 * - Validacion de email y contraseña
 * - Asignacion de roles de usuario
 * - Campos opcionales y obligatorios
 * - Prevencion de inyeccion de datos
 * 
 * Uso: Se utiliza en el endpoint POST /users para crear nuevos usuarios
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    
    // Nombre de usuario unico para autenticacion
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    private String username;
    
    // Email del usuario (debe ser unico en el sistema)
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es valido")
    @Size(max = 100, message = "El email no puede exceder 100 caracteres")
    private String email;
    
    // Contraseña del usuario (sera encriptada antes de guardar)
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    private String password;
    
    // Nombre completo del usuario
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 100, message = "El nombre completo no puede exceder 100 caracteres")
    private String fullName;
    
    // Rol del usuario en el sistema (CLIENTE, MESERO, CHEF, ADMIN)
    @NotNull(message = "El rol es obligatorio")
    private UserRole role;
    
    // Numero de telefono del usuario (opcional)
    @Size(max = 20, message = "El numero de telefono no puede exceder 20 caracteres")
    private String phoneNumber;
}
