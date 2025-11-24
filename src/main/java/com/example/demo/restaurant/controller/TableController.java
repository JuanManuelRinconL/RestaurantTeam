package com.example.demo.restaurant.controller;

import com.example.demo.restaurant.dto.common.ApiResponse;
import com.example.demo.restaurant.dto.common.PageResponse;
import com.example.demo.restaurant.dto.request.CreateTableRequest;
import com.example.demo.restaurant.dto.request.UpdateTableRequest;
import com.example.demo.restaurant.dto.response.TableResponse;
import com.example.demo.restaurant.enums.TableStatus;
import com.example.demo.restaurant.service.TableService;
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
 * Controlador REST para la gestion de mesas
 * 
 * Este controlador es CRITICO para la gestion de mesas del restaurante ya que
 * expone endpoints REST para operaciones de mesas con documentacion OpenAPI
 * completa. Proporciona endpoints seguros y validados para el frontend.
 * 
 * Caracteristicas principales:
 * - Endpoints REST completos para CRUD de mesas
 * - Documentacion OpenAPI con Swagger
 * - Validaciones de entrada con Bean Validation
 * - Respuestas estandarizadas con ApiResponse
 * - Paginacion para consultas grandes
 * - Manejo de errores consistente
 * - Logging para auditoria
 * - Gestion de estados de mesa
 * 
 * Uso: Se utiliza por el frontend para operaciones de gestion de mesas
 */
@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Mesas", description = "API para la gestion de mesas del restaurante")
public class TableController {
    
    // Servicio para operaciones de negocio de mesas
    private final TableService tableService;
    
    // ==================== ENDPOINTS DE CREACION ====================
    
    /**
     * Crea una nueva mesa en el restaurante
     * 
     * @param request DTO con los datos de la mesa a crear
     * @return Respuesta con la mesa creada
     */
    @PostMapping
    @Operation(summary = "Crear mesa", description = "Crea una nueva mesa en el restaurante")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Mesa creada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: numero de mesa ya existe")
    })
    public ResponseEntity<ApiResponse<TableResponse>> createTable(
            @Valid @RequestBody CreateTableRequest request) {
        
        log.info("Creando mesa con numero: {}", request.getTableNumber());
        
        try {
            TableResponse table = tableService.createTable(request);
            ApiResponse<TableResponse> response = ApiResponse.success("Mesa creada exitosamente", table);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al crear mesa: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE CONSULTA ====================
    
    /**
     * Obtiene una mesa por su ID
     * 
     * @param id ID de la mesa
     * @return Respuesta con la mesa encontrada
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener mesa por ID", description = "Obtiene una mesa especifica por su ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesa encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    })
    public ResponseEntity<ApiResponse<TableResponse>> getTableById(
            @Parameter(description = "ID de la mesa") @PathVariable Long id) {
        
        log.debug("Obteniendo mesa con ID: {}", id);
        
        try {
            TableResponse table = tableService.getTableById(id);
            ApiResponse<TableResponse> response = ApiResponse.success(table);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener mesa: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene una mesa por su numero
     * 
     * @param tableNumber Numero de la mesa
     * @return Respuesta con la mesa encontrada
     */
    @GetMapping("/number/{tableNumber}")
    @Operation(summary = "Obtener mesa por numero", description = "Obtiene una mesa especifica por su numero")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesa encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    })
    public ResponseEntity<ApiResponse<TableResponse>> getTableByNumber(
            @Parameter(description = "Numero de la mesa") @PathVariable Integer tableNumber) {
        
        log.debug("Obteniendo mesa con numero: {}", tableNumber);
        
        try {
            TableResponse table = tableService.getTableByNumber(tableNumber);
            ApiResponse<TableResponse> response = ApiResponse.success(table);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener mesa: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene todas las mesas con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Respuesta con mesas paginadas
     */
    @GetMapping
    @Operation(summary = "Obtener todas las mesas", description = "Obtiene todas las mesas con paginacion")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<PageResponse<TableResponse>>> getAllTables(
            @Parameter(description = "Configuracion de paginacion") Pageable pageable) {
        
        log.debug("Obteniendo todas las mesas con paginacion: {}", pageable);
        
        Page<TableResponse> tables = tableService.getAllTables(pageable);
        PageResponse<TableResponse> pageResponse = PageResponse.of(tables);
        ApiResponse<PageResponse<TableResponse>> response = ApiResponse.success(pageResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene mesas por estado
     * 
     * @param status Estado de mesa
     * @return Respuesta con mesas del estado especificado
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Obtener mesas por estado", description = "Obtiene todas las mesas de un estado especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<TableResponse>>> getTablesByStatus(
            @Parameter(description = "Estado de mesa") @PathVariable TableStatus status) {
        
        log.debug("Obteniendo mesas por estado: {}", status);
        
        List<TableResponse> tables = tableService.getTablesByStatus(status);
        ApiResponse<List<TableResponse>> response = ApiResponse.success(tables);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene mesas disponibles
     * 
     * @return Respuesta con mesas disponibles
     */
    @GetMapping("/available")
    @Operation(summary = "Obtener mesas disponibles", description = "Obtiene todas las mesas disponibles")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<TableResponse>>> getAvailableTables() {
        
        log.debug("Obteniendo mesas disponibles");
        
        List<TableResponse> tables = tableService.getAvailableTables();
        ApiResponse<List<TableResponse>> response = ApiResponse.success(tables);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene mesas disponibles con capacidad especifica
     * 
     * @param capacity Capacidad minima requerida
     * @return Respuesta con mesas disponibles con la capacidad especificada
     */
    @GetMapping("/available/capacity/{capacity}")
    @Operation(summary = "Obtener mesas disponibles por capacidad", description = "Obtiene mesas disponibles con capacidad especifica")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<TableResponse>>> getAvailableTablesWithCapacity(
            @Parameter(description = "Capacidad minima requerida") @PathVariable Integer capacity) {
        
        log.debug("Obteniendo mesas disponibles con capacidad: {}", capacity);
        
        List<TableResponse> tables = tableService.getAvailableTablesWithCapacity(capacity);
        ApiResponse<List<TableResponse>> response = ApiResponse.success(tables);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene mesas asignadas a un mesero
     * 
     * @param waiterId ID del mesero
     * @return Respuesta con mesas asignadas al mesero
     */
    @GetMapping("/waiter/{waiterId}")
    @Operation(summary = "Obtener mesas por mesero", description = "Obtiene todas las mesas asignadas a un mesero")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<TableResponse>>> getTablesByWaiter(
            @Parameter(description = "ID del mesero") @PathVariable Long waiterId) {
        
        log.debug("Obteniendo mesas por mesero: {}", waiterId);
        
        List<TableResponse> tables = tableService.getTablesByWaiter(waiterId);
        ApiResponse<List<TableResponse>> response = ApiResponse.success(tables);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene mesas sin mesero asignado
     * 
     * @return Respuesta con mesas sin mesero asignado
     */
    @GetMapping("/without-waiter")
    @Operation(summary = "Obtener mesas sin mesero", description = "Obtiene todas las mesas sin mesero asignado")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<TableResponse>>> getTablesWithoutWaiter() {
        
        log.debug("Obteniendo mesas sin mesero asignado");
        
        List<TableResponse> tables = tableService.getTablesWithoutWaiter();
        ApiResponse<List<TableResponse>> response = ApiResponse.success(tables);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ACTUALIZACION ====================
    
    /**
     * Actualiza una mesa existente
     * 
     * @param id ID de la mesa a actualizar
     * @param request DTO con los datos a actualizar
     * @return Respuesta con la mesa actualizada
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar mesa", description = "Actualiza una mesa existente")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesa actualizada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mesa no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: numero de mesa ya existe")
    })
    public ResponseEntity<ApiResponse<TableResponse>> updateTable(
            @Parameter(description = "ID de la mesa") @PathVariable Long id,
            @Valid @RequestBody UpdateTableRequest request) {
        
        log.info("Actualizando mesa con ID: {}", id);
        
        try {
            TableResponse table = tableService.updateTable(id, request);
            ApiResponse<TableResponse> response = ApiResponse.success("Mesa actualizada exitosamente", table);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al actualizar mesa: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE GESTION DE ESTADO ====================
    
    /**
     * Ocupa una mesa
     * 
     * @param id ID de la mesa a ocupar
     * @return Respuesta con la mesa actualizada
     */
    @PutMapping("/{id}/occupy")
    @Operation(summary = "Ocupar mesa", description = "Cambia el estado de una mesa a ocupada")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesa ocupada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "La mesa no puede ser ocupada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    })
    public ResponseEntity<ApiResponse<TableResponse>> occupyTable(
            @Parameter(description = "ID de la mesa") @PathVariable Long id) {
        
        log.info("Ocupando mesa con ID: {}", id);
        
        try {
            TableResponse table = tableService.occupyTable(id);
            ApiResponse<TableResponse> response = ApiResponse.success("Mesa ocupada exitosamente", table);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al ocupar mesa: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Libera una mesa
     * 
     * @param id ID de la mesa a liberar
     * @return Respuesta con la mesa actualizada
     */
    @PutMapping("/{id}/free")
    @Operation(summary = "Liberar mesa", description = "Cambia el estado de una mesa a disponible")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesa liberada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "La mesa no puede ser liberada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    })
    public ResponseEntity<ApiResponse<TableResponse>> freeTable(
            @Parameter(description = "ID de la mesa") @PathVariable Long id) {
        
        log.info("Liberando mesa con ID: {}", id);
        
        try {
            TableResponse table = tableService.freeTable(id);
            ApiResponse<TableResponse> response = ApiResponse.success("Mesa liberada exitosamente", table);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al liberar mesa: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Reserva una mesa
     * 
     * @param id ID de la mesa a reservar
     * @return Respuesta con la mesa actualizada
     */
    @PutMapping("/{id}/reserve")
    @Operation(summary = "Reservar mesa", description = "Cambia el estado de una mesa a reservada")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesa reservada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "La mesa no puede ser reservada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    })
    public ResponseEntity<ApiResponse<TableResponse>> reserveTable(
            @Parameter(description = "ID de la mesa") @PathVariable Long id) {
        
        log.info("Reservando mesa con ID: {}", id);
        
        try {
            TableResponse table = tableService.reserveTable(id);
            ApiResponse<TableResponse> response = ApiResponse.success("Mesa reservada exitosamente", table);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al reservar mesa: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Pone una mesa en mantenimiento
     * 
     * @param id ID de la mesa a poner en mantenimiento
     * @return Respuesta con la mesa actualizada
     */
    @PutMapping("/{id}/maintenance")
    @Operation(summary = "Poner mesa en mantenimiento", description = "Cambia el estado de una mesa a mantenimiento")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Mesa puesta en mantenimiento exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Mesa no encontrada")
    })
    public ResponseEntity<ApiResponse<TableResponse>> putTableInMaintenance(
            @Parameter(description = "ID de la mesa") @PathVariable Long id) {
        
        log.info("Poniendo mesa en mantenimiento con ID: {}", id);
        
        try {
            TableResponse table = tableService.putTableInMaintenance(id);
            ApiResponse<TableResponse> response = ApiResponse.success("Mesa puesta en mantenimiento exitosamente", table);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al poner mesa en mantenimiento: {}", e.getMessage());
            ApiResponse<TableResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE VALIDACION ====================
    
    /**
     * Verifica si un numero de mesa esta disponible
     * 
     * @param tableNumber Numero de mesa a verificar
     * @param tableId ID de la mesa actual (opcional)
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/number")
    @Operation(summary = "Validar numero de mesa", description = "Verifica si un numero de mesa esta disponible")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> validateTableNumber(
            @Parameter(description = "Numero de mesa a verificar") @RequestParam Integer tableNumber,
            @Parameter(description = "ID de la mesa actual (opcional)") @RequestParam(required = false) Long tableId) {
        
        log.debug("Validando numero de mesa: {} para mesa: {}", tableNumber, tableId);
        
        boolean isAvailable = tableService.isTableNumberAvailable(tableNumber, tableId);
        ApiResponse<Boolean> response = ApiResponse.success(isAvailable);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de mesas por estado
     * 
     * @return Respuesta con estadisticas por estado
     */
    @GetMapping("/statistics/status")
    @Operation(summary = "Estadisticas por estado", description = "Obtiene estadisticas de mesas por estado")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getTableStatisticsByStatus() {
        
        log.debug("Obteniendo estadisticas de mesas por estado");
        
        List<Object[]> statistics = tableService.getTableStatisticsByStatus();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el conteo de mesas disponibles
     * 
     * @return Respuesta con el conteo de mesas disponibles
     */
    @GetMapping("/statistics/available-count")
    @Operation(summary = "Conteo de mesas disponibles", description = "Obtiene el numero de mesas disponibles")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<Long>> getAvailableTablesCount() {
        
        log.debug("Obteniendo conteo de mesas disponibles");
        
        long count = tableService.countAvailableTables();
        ApiResponse<Long> response = ApiResponse.success(count);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene la capacidad total del restaurante
     * 
     * @return Respuesta con la capacidad total
     */
    @GetMapping("/statistics/total-capacity")
    @Operation(summary = "Capacidad total", description = "Obtiene la capacidad total del restaurante")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Capacidad obtenida exitosamente")
    })
    public ResponseEntity<ApiResponse<Long>> getTotalRestaurantCapacity() {
        
        log.debug("Obteniendo capacidad total del restaurante");
        
        Long capacity = tableService.getTotalRestaurantCapacity();
        ApiResponse<Long> response = ApiResponse.success(capacity);
        
        return ResponseEntity.ok(response);
    }
}
