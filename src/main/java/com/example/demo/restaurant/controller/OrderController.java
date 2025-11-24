package com.example.demo.restaurant.controller;

import com.example.demo.restaurant.dto.common.ApiResponse;
import com.example.demo.restaurant.dto.common.PageResponse;
import com.example.demo.restaurant.dto.request.CreateOrderRequest;
import com.example.demo.restaurant.dto.request.UpdateOrderStatusRequest;
import com.example.demo.restaurant.dto.response.OrderResponse;
import com.example.demo.restaurant.enums.OrderStatus;
import com.example.demo.restaurant.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador REST para la gestion de pedidos
 * 
 * Este controlador es CRITICO para la gestion de pedidos del restaurante ya que
 * expone endpoints REST para operaciones de pedidos con documentacion OpenAPI
 * completa. Proporciona endpoints seguros y validados para el frontend.
 * 
 * Caracteristicas principales:
 * - Endpoints REST completos para CRUD de pedidos
 * - Documentacion OpenAPI con Swagger
 * - Validaciones de entrada con Bean Validation
 * - Respuestas estandarizadas con ApiResponse
 * - Paginacion para consultas grandes
 * - Manejo de errores consistente
 * - Logging para auditoria
 * - Gestion del flujo de trabajo de pedidos
 * 
 * Uso: Se utiliza por el frontend para operaciones de gestion de pedidos
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Pedidos", description = "API para la gestion de pedidos del restaurante")
public class OrderController {
    
    // Servicio para operaciones de negocio de pedidos
    private final OrderService orderService;
    
    // ==================== ENDPOINTS DE CREACION ====================
    
    /**
     * Crea un nuevo pedido en el sistema
     * 
     * @param request DTO con los datos del pedido a crear
     * @return Respuesta con el pedido creado
     */
    @PostMapping
    @Operation(summary = "Crear pedido", description = "Crea un nuevo pedido en el sistema")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Pedido creado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: mesa ya tiene pedido activo")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        
        log.info("Creando pedido para mesa: {}", request.getTableId());
        
        try {
            OrderResponse order = orderService.createOrder(request);
            ApiResponse<OrderResponse> response = ApiResponse.success("Pedido creado exitosamente", order);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al crear pedido: {}", e.getMessage());
            ApiResponse<OrderResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE CONSULTA ====================
    
    /**
     * Obtiene un pedido por su ID
     * 
     * @param id ID del pedido
     * @return Respuesta con el pedido encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener pedido por ID", description = "Obtiene un pedido especifico por su ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @Parameter(description = "ID del pedido") @PathVariable Long id) {
        
        log.debug("Obteniendo pedido con ID: {}", id);
        
        try {
            OrderResponse order = orderService.getOrderById(id);
            ApiResponse<OrderResponse> response = ApiResponse.success(order);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener pedido: {}", e.getMessage());
            ApiResponse<OrderResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene todos los pedidos con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Respuesta con pedidos paginados
     */
    @GetMapping
    @Operation(summary = "Obtener todos los pedidos", description = "Obtiene todos los pedidos con paginacion")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedidos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getAllOrders(
            @Parameter(description = "Configuracion de paginacion") Pageable pageable) {
        
        log.debug("Obteniendo todos los pedidos con paginacion: {}", pageable);
        
        Page<OrderResponse> orders = orderService.getAllOrders(pageable);
        PageResponse<OrderResponse> pageResponse = PageResponse.of(orders);
        ApiResponse<PageResponse<OrderResponse>> response = ApiResponse.success(pageResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pedidos activos (no finalizados)
     * 
     * @return Respuesta con pedidos activos
     */
    @GetMapping("/active")
    @Operation(summary = "Obtener pedidos activos", description = "Obtiene todos los pedidos activos (no finalizados)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedidos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getActiveOrders() {
        
        log.debug("Obteniendo pedidos activos");
        
        List<OrderResponse> orders = orderService.getActiveOrders();
        ApiResponse<List<OrderResponse>> response = ApiResponse.success(orders);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pedidos por estado
     * 
     * @param status Estado del pedido
     * @return Respuesta con pedidos del estado especificado
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Obtener pedidos por estado", description = "Obtiene todos los pedidos de un estado especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedidos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByStatus(
            @Parameter(description = "Estado del pedido") @PathVariable OrderStatus status) {
        
        log.debug("Obteniendo pedidos por estado: {}", status);
        
        List<OrderResponse> orders = orderService.getOrdersByStatus(status);
        ApiResponse<List<OrderResponse>> response = ApiResponse.success(orders);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pedidos por mesa
     * 
     * @param tableId ID de la mesa
     * @return Respuesta con pedidos de la mesa especificada
     */
    @GetMapping("/table/{tableId}")
    @Operation(summary = "Obtener pedidos por mesa", description = "Obtiene todos los pedidos de una mesa especifica")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedidos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByTable(
            @Parameter(description = "ID de la mesa") @PathVariable Long tableId) {
        
        log.debug("Obteniendo pedidos por mesa: {}", tableId);
        
        List<OrderResponse> orders = orderService.getOrdersByTable(tableId);
        ApiResponse<List<OrderResponse>> response = ApiResponse.success(orders);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pedidos por cliente
     * 
     * @param clientId ID del cliente
     * @return Respuesta con pedidos del cliente especificado
     */
    @GetMapping("/client/{clientId}")
    @Operation(summary = "Obtener pedidos por cliente", description = "Obtiene todos los pedidos de un cliente especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedidos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByClient(
            @Parameter(description = "ID del cliente") @PathVariable Long clientId) {
        
        log.debug("Obteniendo pedidos por cliente: {}", clientId);
        
        List<OrderResponse> orders = orderService.getOrdersByClient(clientId);
        ApiResponse<List<OrderResponse>> response = ApiResponse.success(orders);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pedidos por mesero
     * 
     * @param waiterId ID del mesero
     * @return Respuesta con pedidos del mesero especificado
     */
    @GetMapping("/waiter/{waiterId}")
    @Operation(summary = "Obtener pedidos por mesero", description = "Obtiene todos los pedidos de un mesero especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedidos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByWaiter(
            @Parameter(description = "ID del mesero") @PathVariable Long waiterId) {
        
        log.debug("Obteniendo pedidos por mesero: {}", waiterId);
        
        List<OrderResponse> orders = orderService.getOrdersByWaiter(waiterId);
        ApiResponse<List<OrderResponse>> response = ApiResponse.success(orders);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pedidos por rango de fechas
     * 
     * @param startDate Fecha de inicio
     * @param endDate Fecha de fin
     * @return Respuesta con pedidos en el rango de fechas especificado
     */
    @GetMapping("/date-range")
    @Operation(summary = "Obtener pedidos por rango de fechas", description = "Obtiene pedidos en un rango de fechas especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedidos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByDateRange(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.debug("Obteniendo pedidos por rango de fechas: {} - {}", startDate, endDate);
        
        List<OrderResponse> orders = orderService.getOrdersByDateRange(startDate, endDate);
        ApiResponse<List<OrderResponse>> response = ApiResponse.success(orders);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ACTUALIZACION ====================
    
    /**
     * Actualiza el estado de un pedido
     * 
     * @param id ID del pedido a actualizar
     * @param request DTO con el nuevo estado
     * @return Respuesta con el pedido actualizado
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Actualizar estado del pedido", description = "Actualiza el estado de un pedido existente")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estado actualizado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Transicion de estado no valida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @Parameter(description = "ID del pedido") @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        
        log.info("Actualizando estado del pedido con ID: {} a {}", id, request.getStatus());
        
        try {
            OrderResponse order = orderService.updateOrderStatus(id, request);
            ApiResponse<OrderResponse> response = ApiResponse.success("Estado actualizado exitosamente", order);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al actualizar estado: {}", e.getMessage());
            ApiResponse<OrderResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Avanza el pedido al siguiente estado valido
     * 
     * @param id ID del pedido
     * @return Respuesta con el pedido actualizado
     */
    @PutMapping("/{id}/advance")
    @Operation(summary = "Avanzar estado del pedido", description = "Avanza el pedido al siguiente estado valido")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estado avanzado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "No se puede avanzar el pedido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> advanceOrderStatus(
            @Parameter(description = "ID del pedido") @PathVariable Long id) {
        
        log.info("Avanzando estado del pedido con ID: {}", id);
        
        try {
            OrderResponse order = orderService.advanceOrderStatus(id);
            ApiResponse<OrderResponse> response = ApiResponse.success("Estado avanzado exitosamente", order);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al avanzar estado: {}", e.getMessage());
            ApiResponse<OrderResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    /**
     * Cancela un pedido
     * 
     * @param id ID del pedido a cancelar
     * @return Respuesta con el pedido cancelado
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancelar pedido", description = "Cancela un pedido existente")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pedido cancelado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "No se puede cancelar el pedido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @Parameter(description = "ID del pedido") @PathVariable Long id) {
        
        log.info("Cancelando pedido con ID: {}", id);
        
        try {
            OrderResponse order = orderService.cancelOrder(id);
            ApiResponse<OrderResponse> response = ApiResponse.success("Pedido cancelado exitosamente", order);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al cancelar pedido: {}", e.getMessage());
            ApiResponse<OrderResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE VALIDACION ====================
    
    /**
     * Verifica si una mesa tiene pedidos activos
     * 
     * @param tableId ID de la mesa
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/table/{tableId}/active")
    @Operation(summary = "Validar pedidos activos por mesa", description = "Verifica si una mesa tiene pedidos activos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> hasActiveOrdersByTable(
            @Parameter(description = "ID de la mesa") @PathVariable Long tableId) {
        
        log.debug("Validando pedidos activos por mesa: {}", tableId);
        
        boolean hasActiveOrders = orderService.hasActiveOrders(tableId);
        ApiResponse<Boolean> response = ApiResponse.success(hasActiveOrders);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verifica si un cliente tiene pedidos activos
     * 
     * @param clientId ID del cliente
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/client/{clientId}/active")
    @Operation(summary = "Validar pedidos activos por cliente", description = "Verifica si un cliente tiene pedidos activos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> hasActiveOrdersByClient(
            @Parameter(description = "ID del cliente") @PathVariable Long clientId) {
        
        log.debug("Validando pedidos activos por cliente: {}", clientId);
        
        boolean hasActiveOrders = orderService.hasActiveOrdersByClient(clientId);
        ApiResponse<Boolean> response = ApiResponse.success(hasActiveOrders);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de pedidos por estado
     * 
     * @return Respuesta con estadisticas por estado
     */
    @GetMapping("/statistics/status")
    @Operation(summary = "Estadisticas por estado", description = "Obtiene estadisticas de pedidos por estado")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getOrderStatisticsByStatus() {
        
        log.debug("Obteniendo estadisticas de pedidos por estado");
        
        List<Object[]> statistics = orderService.getOrderStatisticsByStatus();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene estadisticas de pedidos por dia
     * 
     * @return Respuesta con estadisticas por dia
     */
    @GetMapping("/statistics/daily")
    @Operation(summary = "Estadisticas por dia", description = "Obtiene estadisticas de pedidos por dia")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getOrderStatisticsByDay() {
        
        log.debug("Obteniendo estadisticas de pedidos por dia");
        
        List<Object[]> statistics = orderService.getOrderStatisticsByDay();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el conteo de pedidos activos
     * 
     * @return Respuesta con el conteo de pedidos activos
     */
    @GetMapping("/statistics/active-count")
    @Operation(summary = "Conteo de pedidos activos", description = "Obtiene el numero de pedidos activos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<Long>> getActiveOrdersCount() {
        
        log.debug("Obteniendo conteo de pedidos activos");
        
        long count = orderService.countActiveOrders();
        ApiResponse<Long> response = ApiResponse.success(count);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el total de ventas
     * 
     * @return Respuesta con el total de ventas
     */
    @GetMapping("/statistics/total-sales")
    @Operation(summary = "Total de ventas", description = "Obtiene el total de ventas")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Total obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<java.math.BigDecimal>> getTotalSales() {
        
        log.debug("Obteniendo total de ventas");
        
        java.math.BigDecimal total = orderService.getTotalSales();
        ApiResponse<java.math.BigDecimal> response = ApiResponse.success(total);
        
        return ResponseEntity.ok(response);
    }
}
