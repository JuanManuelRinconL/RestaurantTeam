package com.example.demo.restaurant.controller;

import com.example.demo.restaurant.dto.common.ApiResponse;
import com.example.demo.restaurant.dto.common.PageResponse;
import com.example.demo.restaurant.dto.request.CreateUserRequest;
import com.example.demo.restaurant.dto.request.UpdateUserRequest;
import com.example.demo.restaurant.dto.response.UserResponse;
import com.example.demo.restaurant.enums.UserRole;
import com.example.demo.restaurant.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestion de usuarios
 * 
 * Este controlador es CRITICO para la gestion de usuarios del restaurante ya que
 * expone endpoints REST para operaciones de usuarios con documentacion OpenAPI
 * completa. Proporciona endpoints seguros y validados para el frontend.
 * 
 * Caracteristicas principales:
 * - Endpoints REST completos para CRUD de usuarios
 * - Documentacion OpenAPI con Swagger
 * - Validaciones de entrada con Bean Validation
 * - Respuestas estandarizadas con ApiResponse
 * - Paginacion para consultas grandes
 * - Manejo de errores consistente
 * - Logging para auditoria
 * - Seguridad y validaciones de negocio
 * 
 * Uso: Se utiliza por el frontend para operaciones de gestion de usuarios
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Usuarios", description = "API para la gestion de usuarios del restaurante")
public class UserController {
    
    // Servicio para operaciones de negocio de usuarios
    private final UserService userService;
    
    // ==================== ENDPOINTS DE CREACION ====================
    
    /**
     * Crea un nuevo usuario en el sistema
     * 
     * @param request DTO con los datos del usuario a crear
     * @return Respuesta con el usuario creado
     */
    @PostMapping
    @Operation(summary = "Crear usuario", description = "Crea un nuevo usuario en el sistema")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: email o username ya existe")
    })
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        
        log.info("Creando usuario con email: {}", request.getEmail());
        
        try {
            UserResponse user = userService.createUser(request);
            ApiResponse<UserResponse> response = ApiResponse.success("Usuario creado exitosamente", user);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al crear usuario: {}", e.getMessage());
            ApiResponse<UserResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE CONSULTA ====================
    
    /**
     * Obtiene un usuario por su ID
     * 
     * @param id ID del usuario
     * @return Respuesta con el usuario encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID", description = "Obtiene un usuario especifico por su ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "ID del usuario") @PathVariable Long id) {
        
        log.debug("Obteniendo usuario con ID: {}", id);
        
        try {
            UserResponse user = userService.getUserById(id);
            ApiResponse<UserResponse> response = ApiResponse.success(user);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener usuario: {}", e.getMessage());
            ApiResponse<UserResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene un usuario por su email
     * 
     * @param email Email del usuario
     * @return Respuesta con el usuario encontrado
     */
    @GetMapping("/email/{email}")
    @Operation(summary = "Obtener usuario por email", description = "Obtiene un usuario especifico por su email")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<UserResponse>> getUserByEmail(
            @Parameter(description = "Email del usuario") @PathVariable String email) {
        
        log.debug("Obteniendo usuario con email: {}", email);
        
        try {
            UserResponse user = userService.getUserByEmail(email);
            ApiResponse<UserResponse> response = ApiResponse.success(user);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener usuario: {}", e.getMessage());
            ApiResponse<UserResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene todos los usuarios con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Respuesta con usuarios paginados
     */
    @GetMapping
    @Operation(summary = "Obtener todos los usuarios", description = "Obtiene todos los usuarios con paginacion")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuarios obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @Parameter(description = "Configuracion de paginacion") Pageable pageable) {
        
        log.debug("Obteniendo todos los usuarios con paginacion: {}", pageable);
        
        Page<UserResponse> users = userService.getAllUsers(pageable);
        PageResponse<UserResponse> pageResponse = PageResponse.of(users);
        ApiResponse<PageResponse<UserResponse>> response = ApiResponse.success(pageResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene usuarios por rol
     * 
     * @param role Rol de usuario
     * @return Respuesta con usuarios del rol especificado
     */
    @GetMapping("/role/{role}")
    @Operation(summary = "Obtener usuarios por rol", description = "Obtiene todos los usuarios de un rol especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuarios obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByRole(
            @Parameter(description = "Rol de usuario") @PathVariable UserRole role) {
        
        log.debug("Obteniendo usuarios por rol: {}", role);
        
        List<UserResponse> users = userService.getUsersByRole(role);
        ApiResponse<List<UserResponse>> response = ApiResponse.success(users);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene usuarios activos por rol con paginacion
     * 
     * @param role Rol de usuario
     * @param pageable Configuracion de paginacion
     * @return Respuesta con usuarios activos del rol especificado
     */
    @GetMapping("/role/{role}/active")
    @Operation(summary = "Obtener usuarios activos por rol", description = "Obtiene usuarios activos de un rol especifico con paginacion")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuarios obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getActiveUsersByRole(
            @Parameter(description = "Rol de usuario") @PathVariable UserRole role,
            @Parameter(description = "Configuracion de paginacion") Pageable pageable) {
        
        log.debug("Obteniendo usuarios activos por rol: {} con paginacion: {}", role, pageable);
        
        Page<UserResponse> users = userService.getActiveUsersByRole(role, pageable);
        PageResponse<UserResponse> pageResponse = PageResponse.of(users);
        ApiResponse<PageResponse<UserResponse>> response = ApiResponse.success(pageResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene meseros activos con mesas asignadas
     * 
     * @return Respuesta con meseros activos con mesas asignadas
     */
    @GetMapping("/waiters/with-tables")
    @Operation(summary = "Obtener meseros con mesas asignadas", description = "Obtiene meseros activos que tienen mesas asignadas")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Meseros obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<UserResponse>>> getActiveWaitersWithAssignedTables() {
        
        log.debug("Obteniendo meseros activos con mesas asignadas");
        
        List<UserResponse> waiters = userService.getActiveWaitersWithAssignedTables();
        ApiResponse<List<UserResponse>> response = ApiResponse.success(waiters);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ACTUALIZACION ====================
    
    /**
     * Actualiza un usuario existente
     * 
     * @param id ID del usuario a actualizar
     * @param request DTO con los datos a actualizar
     * @return Respuesta con el usuario actualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario", description = "Actualiza un usuario existente")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: email o username ya existe")
    })
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        
        log.info("Actualizando usuario con ID: {}", id);
        
        try {
            UserResponse user = userService.updateUser(id, request);
            ApiResponse<UserResponse> response = ApiResponse.success("Usuario actualizado exitosamente", user);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al actualizar usuario: {}", e.getMessage());
            ApiResponse<UserResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE GESTION DE ESTADO ====================
    
    /**
     * Desactiva un usuario
     * 
     * @param id ID del usuario a desactivar
     * @return Respuesta de confirmacion
     */
    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Desactivar usuario", description = "Desactiva un usuario (eliminacion logica)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario desactivado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<Void>> deactivateUser(
            @Parameter(description = "ID del usuario") @PathVariable Long id) {
        
        log.info("Desactivando usuario con ID: {}", id);
        
        try {
            userService.deactivateUser(id);
            ApiResponse<Void> response = ApiResponse.success("Usuario desactivado exitosamente");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al desactivar usuario: {}", e.getMessage());
            ApiResponse<Void> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Activa un usuario
     * 
     * @param id ID del usuario a activar
     * @return Respuesta de confirmacion
     */
    @PutMapping("/{id}/activate")
    @Operation(summary = "Activar usuario", description = "Activa un usuario")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario activado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<ApiResponse<Void>> activateUser(
            @Parameter(description = "ID del usuario") @PathVariable Long id) {
        
        log.info("Activando usuario con ID: {}", id);
        
        try {
            userService.activateUser(id);
            ApiResponse<Void> response = ApiResponse.success("Usuario activado exitosamente");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al activar usuario: {}", e.getMessage());
            ApiResponse<Void> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE VALIDACION ====================
    
    /**
     * Verifica si un email esta disponible
     * 
     * @param email Email a verificar
     * @param userId ID del usuario actual (opcional)
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/email")
    @Operation(summary = "Validar email", description = "Verifica si un email esta disponible")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> validateEmail(
            @Parameter(description = "Email a verificar") @RequestParam String email,
            @Parameter(description = "ID del usuario actual (opcional)") @RequestParam(required = false) Long userId) {
        
        log.debug("Validando email: {} para usuario: {}", email, userId);
        
        boolean isAvailable = userService.isEmailAvailable(email, userId);
        ApiResponse<Boolean> response = ApiResponse.success(isAvailable);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verifica si un nombre de usuario esta disponible
     * 
     * @param username Nombre de usuario a verificar
     * @param userId ID del usuario actual (opcional)
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/username")
    @Operation(summary = "Validar nombre de usuario", description = "Verifica si un nombre de usuario esta disponible")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> validateUsername(
            @Parameter(description = "Nombre de usuario a verificar") @RequestParam String username,
            @Parameter(description = "ID del usuario actual (opcional)") @RequestParam(required = false) Long userId) {
        
        log.debug("Validando username: {} para usuario: {}", username, userId);
        
        boolean isAvailable = userService.isUsernameAvailable(username, userId);
        ApiResponse<Boolean> response = ApiResponse.success(isAvailable);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de usuarios por rol
     * 
     * @return Respuesta con estadisticas por rol
     */
    @GetMapping("/statistics/role")
    @Operation(summary = "Estadisticas por rol", description = "Obtiene estadisticas de usuarios por rol")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getUserStatisticsByRole() {
        
        log.debug("Obteniendo estadisticas de usuarios por rol");
        
        List<Object[]> statistics = userService.getUserStatisticsByRole();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el conteo de usuarios activos
     * 
     * @return Respuesta con el conteo de usuarios activos
     */
    @GetMapping("/statistics/active-count")
    @Operation(summary = "Conteo de usuarios activos", description = "Obtiene el numero de usuarios activos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<Long>> getActiveUsersCount() {
        
        log.debug("Obteniendo conteo de usuarios activos");
        
        long count = userService.countActiveUsers();
        ApiResponse<Long> response = ApiResponse.success(count);
        
        return ResponseEntity.ok(response);
    }
}
