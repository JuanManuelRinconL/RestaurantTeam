package com.example.demo.restaurant.service;

import com.example.demo.restaurant.dto.request.CreateUserRequest;
import com.example.demo.restaurant.dto.request.UpdateUserRequest;
import com.example.demo.restaurant.dto.response.UserResponse;
import com.example.demo.restaurant.entity.User;
import com.example.demo.restaurant.enums.UserRole;
import com.example.demo.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio para la gestion de usuarios
 * 
 * Este servicio es CRITICO para la gestion de usuarios del restaurante ya que
 * incluye toda la logica de negocio para operaciones de usuarios, validaciones
 * de seguridad y gestion de roles. Proporciona metodos transaccionales para
 * mantener la integridad de los datos de usuarios.
 * 
 * Caracteristicas principales:
 * - Operaciones CRUD completas para usuarios
 * - Validaciones de negocio y seguridad
 * - Gestion de roles y permisos
 * - Encriptacion de contraseñas
 * - Validaciones de unicidad
 * - Paginacion para consultas grandes
 * - Transacciones para integridad de datos
 * - Logging para auditoria
 * 
 * Uso: Se utiliza en controladores para operaciones de gestion de usuarios
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserService {
    
    // Repositorio para operaciones de base de datos de usuarios
    private final UserRepository userRepository;
    
    // Codificador de contraseñas para seguridad
    private final PasswordEncoder passwordEncoder;
    
    // ==================== METODOS DE CREACION ====================
    
    /**
     * Crea un nuevo usuario en el sistema
     * 
     * Este metodo es CRITICO para la seguridad ya que valida la unicidad
     * de datos sensibles y encripta la contraseña antes de guardar.
     * 
     * @param request DTO con los datos del usuario a crear
     * @return UserResponse con los datos del usuario creado
     * @throws IllegalArgumentException si el email o username ya existen
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        log.info("Creando nuevo usuario con email: {}", request.getEmail());
        
        // Validar unicidad de email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("El email ya esta registrado: " + request.getEmail());
        }
        
        // Validar unicidad de username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya existe: " + request.getUsername());
        }
        
        // Validar unicidad de telefono si se proporciona
        if (request.getPhoneNumber() != null && 
            userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new IllegalArgumentException("El numero de telefono ya esta registrado: " + request.getPhoneNumber());
        }
        
        // Crear entidad usuario
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(request.getRole())
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .build();
        
        // Guardar usuario
        User savedUser = userRepository.save(user);
        log.info("Usuario creado exitosamente con ID: {}", savedUser.getId());
        
        return mapToUserResponse(savedUser);
    }
    
    // ==================== METODOS DE CONSULTA ====================
    
    /**
     * Obtiene un usuario por su ID
     * 
     * @param id ID del usuario a buscar
     * @return UserResponse con los datos del usuario
     * @throws IllegalArgumentException si el usuario no existe
     */
    public UserResponse getUserById(Long id) {
        log.debug("Buscando usuario por ID: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
        
        return mapToUserResponse(user);
    }
    
    /**
     * Obtiene un usuario por su email
     * 
     * @param email Email del usuario a buscar
     * @return UserResponse con los datos del usuario
     * @throws IllegalArgumentException si el usuario no existe
     */
    public UserResponse getUserByEmail(String email) {
        log.debug("Buscando usuario por email: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con email: " + email));
        
        return mapToUserResponse(user);
    }
    
    /**
     * Obtiene un usuario por su nombre de usuario
     * 
     * @param username Nombre de usuario a buscar
     * @return UserResponse con los datos del usuario
     * @throws IllegalArgumentException si el usuario no existe
     */
    public UserResponse getUserByUsername(String username) {
        log.debug("Buscando usuario por username: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con username: " + username));
        
        return mapToUserResponse(user);
    }
    
    /**
     * Obtiene todos los usuarios con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Page con usuarios paginados
     */
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        log.debug("Obteniendo todos los usuarios con paginacion: {}", pageable);
        
        Page<User> users = userRepository.findAll(pageable);
        return users.map(this::mapToUserResponse);
    }
    
    /**
     * Obtiene usuarios por rol
     * 
     * @param role Rol de usuario a buscar
     * @return Lista de usuarios con el rol especificado
     */
    public List<UserResponse> getUsersByRole(UserRole role) {
        log.debug("Obteniendo usuarios por rol: {}", role);
        
        List<User> users = userRepository.findByRoleAndIsActive(role, true);
        return users.stream()
                .map(this::mapToUserResponse)
                .toList();
    }
    
    /**
     * Obtiene usuarios activos por rol con paginacion
     * 
     * @param role Rol de usuario a buscar
     * @param pageable Configuracion de paginacion
     * @return Page con usuarios activos del rol especificado
     */
    public Page<UserResponse> getActiveUsersByRole(UserRole role, Pageable pageable) {
        log.debug("Obteniendo usuarios activos por rol: {} con paginacion: {}", role, pageable);
        
        Page<User> users = userRepository.findActiveUsersByRole(role, pageable);
        return users.map(this::mapToUserResponse);
    }
    
    /**
     * Obtiene meseros activos con mesas asignadas
     * 
     * @return Lista de meseros activos con mesas asignadas
     */
    public List<UserResponse> getActiveWaitersWithAssignedTables() {
        log.debug("Obteniendo meseros activos con mesas asignadas");
        
        List<User> waiters = userRepository.findActiveWaitersWithAssignedTables();
        return waiters.stream()
                .map(this::mapToUserResponse)
                .toList();
    }
    
    // ==================== METODOS DE ACTUALIZACION ====================
    
    /**
     * Actualiza un usuario existente
     * 
     * Este metodo es CRITICO para la seguridad ya que valida la unicidad
     * de datos sensibles y encripta la contraseña si se proporciona.
     * 
     * @param id ID del usuario a actualizar
     * @param request DTO con los datos a actualizar
     * @return UserResponse con los datos del usuario actualizado
     * @throws IllegalArgumentException si el usuario no existe o hay conflictos de unicidad
     */
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        log.info("Actualizando usuario con ID: {}", id);
        
        // Buscar usuario existente
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
        
        // Validar unicidad de email si se proporciona
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("El email ya esta registrado: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        
        // Validar unicidad de username si se proporciona
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new IllegalArgumentException("El nombre de usuario ya existe: " + request.getUsername());
            }
            user.setUsername(request.getUsername());
        }
        
        // Validar unicidad de telefono si se proporciona
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(user.getPhoneNumber())) {
            if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new IllegalArgumentException("El numero de telefono ya esta registrado: " + request.getPhoneNumber());
            }
            user.setPhoneNumber(request.getPhoneNumber());
        }
        
        // Actualizar campos opcionales
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }
        
        // Guardar cambios
        User updatedUser = userRepository.save(user);
        log.info("Usuario actualizado exitosamente con ID: {}", updatedUser.getId());
        
        return mapToUserResponse(updatedUser);
    }
    
    // ==================== METODOS DE ELIMINACION ====================
    
    /**
     * Desactiva un usuario (eliminacion logica)
     * 
     * @param id ID del usuario a desactivar
     * @throws IllegalArgumentException si el usuario no existe
     */
    @Transactional
    public void deactivateUser(Long id) {
        log.info("Desactivando usuario con ID: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
        
        user.setIsActive(false);
        userRepository.save(user);
        
        log.info("Usuario desactivado exitosamente con ID: {}", id);
    }
    
    /**
     * Activa un usuario
     * 
     * @param id ID del usuario a activar
     * @throws IllegalArgumentException si el usuario no existe
     */
    @Transactional
    public void activateUser(Long id) {
        log.info("Activando usuario con ID: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
        
        user.setIsActive(true);
        userRepository.save(user);
        
        log.info("Usuario activado exitosamente con ID: {}", id);
    }
    
    // ==================== METODOS DE VALIDACION ====================
    
    /**
     * Verifica si un email esta disponible
     * 
     * @param email Email a verificar
     * @param userId ID del usuario actual (opcional para creacion)
     * @return true si el email esta disponible, false en caso contrario
     */
    public boolean isEmailAvailable(String email, Long userId) {
        return userRepository.isEmailAvailable(email, userId);
    }
    
    /**
     * Verifica si un nombre de usuario esta disponible
     * 
     * @param username Nombre de usuario a verificar
     * @param userId ID del usuario actual (opcional para creacion)
     * @return true si el username esta disponible, false en caso contrario
     */
    public boolean isUsernameAvailable(String username, Long userId) {
        return userRepository.isUsernameAvailable(username, userId);
    }
    
    /**
     * Verifica si un telefono esta disponible
     * 
     * @param phoneNumber Telefono a verificar
     * @param userId ID del usuario actual (opcional para creacion)
     * @return true si el telefono esta disponible, false en caso contrario
     */
    public boolean isPhoneNumberAvailable(String phoneNumber, Long userId) {
        return userRepository.isPhoneNumberAvailable(phoneNumber, userId);
    }
    
    // ==================== METODOS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de usuarios por rol
     * 
     * @return Lista de estadisticas por rol
     */
    public List<Object[]> getUserStatisticsByRole() {
        log.debug("Obteniendo estadisticas de usuarios por rol");
        return userRepository.getUserStatisticsByRole();
    }
    
    /**
     * Cuenta usuarios activos totales
     * 
     * @return Cantidad de usuarios activos
     */
    public long countActiveUsers() {
        return userRepository.countActiveUsers();
    }
    
    /**
     * Cuenta usuarios inactivos totales
     * 
     * @return Cantidad de usuarios inactivos
     */
    public long countInactiveUsers() {
        return userRepository.countInactiveUsers();
    }
    
    // ==================== METODOS PRIVADOS ====================
    
    /**
     * Mapea una entidad User a UserResponse
     * 
     * @param user Entidad User a mapear
     * @return UserResponse mapeado
     */
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .phoneNumber(user.getPhoneNumber())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
