package com.example.demo.restaurant.service;

import com.example.demo.restaurant.dto.request.CreateTableRequest;
import com.example.demo.restaurant.dto.request.UpdateTableRequest;
import com.example.demo.restaurant.dto.response.TableResponse;
import com.example.demo.restaurant.entity.RestaurantTable;
import com.example.demo.restaurant.entity.User;
import com.example.demo.restaurant.enums.TableStatus;
import com.example.demo.restaurant.repository.TableRepository;
import com.example.demo.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio para la gestion de mesas
 * 
 * Este servicio es CRITICO para la gestion de mesas del restaurante ya que
 * incluye toda la logica de negocio para operaciones de mesas, validaciones
 * de disponibilidad y gestion de asignacion de meseros. Proporciona metodos
 * transaccionales para mantener la integridad de los datos de mesas.
 * 
 * Caracteristicas principales:
 * - Operaciones CRUD completas para mesas
 * - Validaciones de negocio y disponibilidad
 * - Gestion de estados de mesa
 * - Asignacion y reasignacion de meseros
 * - Validaciones de unicidad de numero de mesa
 * - Paginacion para consultas grandes
 * - Transacciones para integridad de datos
 * - Logging para auditoria
 * 
 * Uso: Se utiliza en controladores para operaciones de gestion de mesas
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TableService {
    
    // Repositorio para operaciones de base de datos de mesas
    private final TableRepository tableRepository;
    
    // Repositorio para operaciones de usuarios (meseros)
    private final UserRepository userRepository;
    
    // ==================== METODOS DE CREACION ====================
    
    /**
     * Crea una nueva mesa en el restaurante
     * 
     * Este metodo es CRITICO para la configuracion del restaurante ya que
     * valida la unicidad del numero de mesa y asigna meseros si se especifica.
     * 
     * @param request DTO con los datos de la mesa a crear
     * @return TableResponse con los datos de la mesa creada
     * @throws IllegalArgumentException si el numero de mesa ya existe o el mesero no es valido
     */
    @Transactional
    public TableResponse createTable(CreateTableRequest request) {
        log.info("Creando nueva mesa con numero: {}", request.getTableNumber());
        
        // Validar unicidad del numero de mesa
        if (tableRepository.existsByTableNumber(request.getTableNumber())) {
            throw new IllegalArgumentException("El numero de mesa ya existe: " + request.getTableNumber());
        }
        
        // Validar mesero asignado si se proporciona
        User assignedWaiter = null;
        if (request.getAssignedWaiterId() != null) {
            assignedWaiter = userRepository.findById(request.getAssignedWaiterId())
                    .orElseThrow(() -> new IllegalArgumentException("Mesero no encontrado con ID: " + request.getAssignedWaiterId()));
            
            // Validar que el usuario sea un mesero
            if (!assignedWaiter.getRole().name().equals("MESERO")) {
                throw new IllegalArgumentException("El usuario asignado no es un mesero: " + request.getAssignedWaiterId());
            }
            
            // Validar que el mesero este activo
            if (!assignedWaiter.getIsActive()) {
                throw new IllegalArgumentException("El mesero asignado no esta activo: " + request.getAssignedWaiterId());
            }
        }
        
        // Crear entidad mesa
        RestaurantTable table = RestaurantTable.builder()
                .tableNumber(request.getTableNumber())
                .capacity(request.getCapacity())
                .locationDescription(request.getLocationDescription())
                .assignedWaiter(assignedWaiter)
                .status(TableStatus.DISPONIBLE)
                .build();
        
        // Guardar mesa
        RestaurantTable savedRestaurantTable = tableRepository.save(table);
        log.info("Mesa creada exitosamente con ID: {}", savedRestaurantTable.getId());
        
        return mapToTableResponse(savedRestaurantTable);
    }
    
    // ==================== METODOS DE CONSULTA ====================
    
    /**
     * Obtiene una mesa por su ID
     * 
     * @param id ID de la mesa a buscar
     * @return TableResponse con los datos de la mesa
     * @throws IllegalArgumentException si la mesa no existe
     */
    public TableResponse getTableById(Long id) {
        log.debug("Buscando mesa por ID: {}", id);
        
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con ID: " + id));
        
        return mapToTableResponse(table);
    }
    
    /**
     * Obtiene una mesa por su numero
     * 
     * @param tableNumber Numero de la mesa a buscar
     * @return TableResponse con los datos de la mesa
     * @throws IllegalArgumentException si la mesa no existe
     */
    public TableResponse getTableByNumber(Integer tableNumber) {
        log.debug("Buscando mesa por numero: {}", tableNumber);
        
        RestaurantTable table = tableRepository.findByTableNumber(tableNumber)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con numero: " + tableNumber));
        
        return mapToTableResponse(table);
    }
    
    /**
     * Obtiene todas las mesas con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Page con mesas paginadas
     */
    public Page<TableResponse> getAllTables(Pageable pageable) {
        log.debug("Obteniendo todas las mesas con paginacion: {}", pageable);
        
        Page<RestaurantTable> tables = tableRepository.findAll(pageable);
        return tables.map(this::mapToTableResponse);
    }
    
    /**
     * Obtiene mesas por estado
     * 
     * @param status Estado de mesa a buscar
     * @return Lista de mesas con el estado especificado
     */
    public List<TableResponse> getTablesByStatus(TableStatus status) {
        log.debug("Obteniendo mesas por estado: {}", status);
        
        List<RestaurantTable> tables = tableRepository.findByStatus(status);
        return tables.stream()
                .map(this::mapToTableResponse)
                .toList();
    }
    
    /**
     * Obtiene mesas disponibles
     * 
     * @return Lista de mesas disponibles
     */
    public List<TableResponse> getAvailableTables() {
        log.debug("Obteniendo mesas disponibles");
        
        List<RestaurantTable> tables = tableRepository.findAvailableRestaurantTables();
        return tables.stream()
                .map(this::mapToTableResponse)
                .toList();
    }
    
    /**
     * Obtiene mesas disponibles con capacidad especifica
     * 
     * @param capacity Capacidad minima requerida
     * @return Lista de mesas disponibles con la capacidad especificada
     */
    public List<TableResponse> getAvailableTablesWithCapacity(Integer capacity) {
        log.debug("Obteniendo mesas disponibles con capacidad: {}", capacity);
        
        List<RestaurantTable> tables = tableRepository.findAvailableRestaurantTablesWithCapacity(capacity);
        return tables.stream()
                .map(this::mapToTableResponse)
                .toList();
    }
    
    /**
     * Obtiene mesas asignadas a un mesero
     * 
     * @param waiterId ID del mesero
     * @return Lista de mesas asignadas al mesero
     */
    public List<TableResponse> getTablesByWaiter(Long waiterId) {
        log.debug("Obteniendo mesas asignadas al mesero: {}", waiterId);
        
        List<RestaurantTable> tables = tableRepository.findRestaurantTablesByWaiterId(waiterId);
        return tables.stream()
                .map(this::mapToTableResponse)
                .toList();
    }
    
    /**
     * Obtiene mesas sin mesero asignado
     * 
     * @return Lista de mesas sin mesero asignado
     */
    public List<TableResponse> getTablesWithoutWaiter() {
        log.debug("Obteniendo mesas sin mesero asignado");
        
        List<RestaurantTable> tables = tableRepository.findRestaurantTablesWithoutWaiter();
        return tables.stream()
                .map(this::mapToTableResponse)
                .toList();
    }
    
    // ==================== METODOS DE ACTUALIZACION ====================
    
    /**
     * Actualiza una mesa existente
     * 
     * Este metodo es CRITICO para la gestion de mesas ya que valida la
     * unicidad del numero de mesa y gestiona la asignacion de meseros.
     * 
     * @param id ID de la mesa a actualizar
     * @param request DTO con los datos a actualizar
     * @return TableResponse con los datos de la mesa actualizada
     * @throws IllegalArgumentException si la mesa no existe o hay conflictos de unicidad
     */
    @Transactional
    public TableResponse updateTable(Long id, UpdateTableRequest request) {
        log.info("Actualizando mesa con ID: {}", id);
        
        // Buscar mesa existente
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con ID: " + id));
        
        // Validar unicidad del numero de mesa si se proporciona
        if (request.getTableNumber() != null && !request.getTableNumber().equals(table.getTableNumber())) {
            if (tableRepository.existsByTableNumber(request.getTableNumber())) {
                throw new IllegalArgumentException("El numero de mesa ya existe: " + request.getTableNumber());
            }
            table.setTableNumber(request.getTableNumber());
        }
        
        // Actualizar capacidad si se proporciona
        if (request.getCapacity() != null) {
            table.setCapacity(request.getCapacity());
        }
        
        // Actualizar descripcion de ubicacion si se proporciona
        if (request.getLocationDescription() != null) {
            table.setLocationDescription(request.getLocationDescription());
        }
        
        // Actualizar estado si se proporciona
        if (request.getStatus() != null) {
            table.setStatus(request.getStatus());
        }
        
        // Actualizar mesero asignado si se proporciona
        if (request.getAssignedWaiterId() != null) {
            if (request.getAssignedWaiterId() == 0) {
                // Desasignar mesero
                table.setAssignedWaiter(null);
            } else {
                // Asignar nuevo mesero
                User assignedWaiter = userRepository.findById(request.getAssignedWaiterId())
                        .orElseThrow(() -> new IllegalArgumentException("Mesero no encontrado con ID: " + request.getAssignedWaiterId()));
                
                // Validar que el usuario sea un mesero
                if (!assignedWaiter.getRole().name().equals("MESERO")) {
                    throw new IllegalArgumentException("El usuario asignado no es un mesero: " + request.getAssignedWaiterId());
                }
                
                // Validar que el mesero este activo
                if (!assignedWaiter.getIsActive()) {
                    throw new IllegalArgumentException("El mesero asignado no esta activo: " + request.getAssignedWaiterId());
                }
                
                table.setAssignedWaiter(assignedWaiter);
            }
        }
        
        // Guardar cambios
        RestaurantTable updatedRestaurantTable = tableRepository.save(table);
        log.info("Mesa actualizada exitosamente con ID: {}", updatedRestaurantTable.getId());
        
        return mapToTableResponse(updatedRestaurantTable);
    }
    
    // ==================== METODOS DE GESTION DE ESTADO ====================
    
    /**
     * Ocupa una mesa
     * 
     * @param id ID de la mesa a ocupar
     * @return TableResponse con los datos de la mesa actualizada
     * @throws IllegalArgumentException si la mesa no existe o no puede ser ocupada
     */
    @Transactional
    public TableResponse occupyTable(Long id) {
        log.info("Ocupando mesa con ID: {}", id);
        
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con ID: " + id));
        
        if (!table.getStatus().canReceiveOrders()) {
            throw new IllegalArgumentException("La mesa no puede ser ocupada en su estado actual: " + table.getStatus());
        }
        
        table.setStatus(TableStatus.OCUPADA);
        RestaurantTable updatedRestaurantTable = tableRepository.save(table);
        
        log.info("Mesa ocupada exitosamente con ID: {}", id);
        return mapToTableResponse(updatedRestaurantTable);
    }
    
    /**
     * Libera una mesa
     * 
     * @param id ID de la mesa a liberar
     * @return TableResponse con los datos de la mesa actualizada
     * @throws IllegalArgumentException si la mesa no existe o no puede ser liberada
     */
    @Transactional
    public TableResponse freeTable(Long id) {
        log.info("Liberando mesa con ID: {}", id);
        
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con ID: " + id));
        
        if (!table.getStatus().canBeFreed()) {
            throw new IllegalArgumentException("La mesa no puede ser liberada en su estado actual: " + table.getStatus());
        }
        
        table.setStatus(TableStatus.DISPONIBLE);
        RestaurantTable updatedRestaurantTable = tableRepository.save(table);
        
        log.info("Mesa liberada exitosamente con ID: {}", id);
        return mapToTableResponse(updatedRestaurantTable);
    }
    
    /**
     * Reserva una mesa
     * 
     * @param id ID de la mesa a reservar
     * @return TableResponse con los datos de la mesa actualizada
     * @throws IllegalArgumentException si la mesa no existe o no puede ser reservada
     */
    @Transactional
    public TableResponse reserveTable(Long id) {
        log.info("Reservando mesa con ID: {}", id);
        
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con ID: " + id));
        
        if (!table.getStatus().canReceiveOrders()) {
            throw new IllegalArgumentException("La mesa no puede ser reservada en su estado actual: " + table.getStatus());
        }
        
        table.setStatus(TableStatus.RESERVADA);
        RestaurantTable updatedRestaurantTable = tableRepository.save(table);
        
        log.info("Mesa reservada exitosamente con ID: {}", id);
        return mapToTableResponse(updatedRestaurantTable);
    }
    
    /**
     * Pone una mesa en mantenimiento
     * 
     * @param id ID de la mesa a poner en mantenimiento
     * @return TableResponse con los datos de la mesa actualizada
     * @throws IllegalArgumentException si la mesa no existe
     */
    @Transactional
    public TableResponse putTableInMaintenance(Long id) {
        log.info("Poniendo mesa en mantenimiento con ID: {}", id);
        
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con ID: " + id));
        
        table.setStatus(TableStatus.MANTENIMIENTO);
        RestaurantTable updatedRestaurantTable = tableRepository.save(table);
        
        log.info("Mesa puesta en mantenimiento exitosamente con ID: {}", id);
        return mapToTableResponse(updatedRestaurantTable);
    }
    
    // ==================== METODOS DE VALIDACION ====================
    
    /**
     * Verifica si un numero de mesa esta disponible
     * 
     * @param tableNumber Numero de mesa a verificar
     * @param tableId ID de la mesa actual (opcional para creacion)
     * @return true si el numero de mesa esta disponible, false en caso contrario
     */
    public boolean isTableNumberAvailable(Integer tableNumber, Long tableId) {
        return tableRepository.isTableNumberAvailable(tableNumber, tableId);
    }
    
    /**
     * Verifica si una mesa puede ser ocupada
     * 
     * @param tableId ID de la mesa
     * @return true si la mesa puede ser ocupada, false en caso contrario
     */
    public boolean canRestaurantTableBeOccupied(Long tableId) {
        return tableRepository.canRestaurantTableBeOccupied(tableId);
    }
    
    /**
     * Verifica si una mesa puede ser liberada
     * 
     * @param tableId ID de la mesa
     * @return true si la mesa puede ser liberada, false en caso contrario
     */
    public boolean canRestaurantTableBeFreed(Long tableId) {
        return tableRepository.canRestaurantTableBeFreed(tableId);
    }
    
    // ==================== METODOS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de mesas por estado
     * 
     * @return Lista de estadisticas por estado
     */
    public List<Object[]> getTableStatisticsByStatus() {
        log.debug("Obteniendo estadisticas de mesas por estado");
        return tableRepository.getRestaurantTableStatisticsByStatus();
    }
    
    /**
     * Cuenta mesas disponibles
     * 
     * @return Cantidad de mesas disponibles
     */
    public long countAvailableTables() {
        return tableRepository.countAvailableRestaurantTables();
    }
    
    /**
     * Cuenta mesas ocupadas
     * 
     * @return Cantidad de mesas ocupadas
     */
    public long countOccupiedRestaurantTables() {
        return tableRepository.countOccupiedRestaurantTables();
    }
    
    /**
     * Obtiene la capacidad total del restaurante
     * 
     * @return Capacidad total del restaurante
     */
    public Long getTotalRestaurantCapacity() {
        return tableRepository.getTotalRestaurantCapacity();
    }
    
    /**
     * Obtiene la capacidad ocupada actual
     * 
     * @return Capacidad ocupada actual
     */
    public Long getCurrentOccupiedCapacity() {
        return tableRepository.getCurrentOccupiedCapacity();
    }
    
    // ==================== METODOS PRIVADOS ====================
    
    /**
     * Mapea una entidad RestaurantTable a TableResponse
     * 
     * @param table Entidad RestaurantTable a mapear
     * @return TableResponse mapeado
     */
    private TableResponse mapToTableResponse(RestaurantTable table) {
        return TableResponse.builder()
                .id(table.getId())
                .tableNumber(table.getTableNumber())
                .status(table.getStatus())
                .capacity(table.getCapacity())
                .locationDescription(table.getLocationDescription())
                .assignedWaiterId(table.getAssignedWaiter() != null ? table.getAssignedWaiter().getId() : null)
                .assignedWaiterName(table.getAssignedWaiter() != null ? table.getAssignedWaiter().getFullName() : null)
                .activeOrderId(null) // TODO: Implementar cuando se agregue la relacion con pedidos
                .hasActiveOrder(false) // TODO: Implementar cuando se agregue la relacion con pedidos
                .createdAt(table.getCreatedAt())
                .updatedAt(table.getUpdatedAt())
                .build();
    }
}
