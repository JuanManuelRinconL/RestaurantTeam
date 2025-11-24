package com.example.demo.restaurant.controller;

import com.example.demo.restaurant.dto.common.ApiResponse;
import com.example.demo.restaurant.dto.common.PageResponse;
import com.example.demo.restaurant.dto.request.CreatePaymentRequest;
import com.example.demo.restaurant.dto.response.PaymentResponse;
import com.example.demo.restaurant.enums.PaymentMethod;
import com.example.demo.restaurant.service.PaymentService;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador REST para la gestion de pagos
 * 
 * Este controlador es CRITICO para la gestion financiera del restaurante ya que
 * expone endpoints REST para operaciones de pagos con documentacion OpenAPI
 * completa. Proporciona endpoints seguros y validados para el frontend.
 * 
 * Caracteristicas principales:
 * - Endpoints REST completos para CRUD de pagos
 * - Documentacion OpenAPI con Swagger
 * - Validaciones de entrada con Bean Validation
 * - Respuestas estandarizadas con ApiResponse
 * - Paginacion para consultas grandes
 * - Manejo de errores consistente
 * - Logging para auditoria financiera
 * - Gestion de estados de pago
 * 
 * Uso: Se utiliza por el frontend para operaciones de gestion de pagos
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Pagos", description = "API para la gestion de pagos del restaurante")
public class PaymentController {
    
    // Servicio para operaciones de negocio de pagos
    private final PaymentService paymentService;
    
    // ==================== ENDPOINTS DE CREACION ====================
    
    /**
     * Crea un nuevo pago en el sistema
     * 
     * @param request DTO con los datos del pago a crear
     * @return Respuesta con el pago creado
     */
    @PostMapping
    @Operation(summary = "Crear pago", description = "Crea un nuevo pago en el sistema")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Pago creado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: pedido ya tiene pago")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody CreatePaymentRequest request) {
        
        log.info("Creando pago para pedido: {}", request.getOrderId());
        
        try {
            PaymentResponse payment = paymentService.createPayment(request);
            ApiResponse<PaymentResponse> response = ApiResponse.success("Pago creado exitosamente", payment);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al crear pago: {}", e.getMessage());
            ApiResponse<PaymentResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE CONSULTA ====================
    
    /**
     * Obtiene un pago por su ID
     * 
     * @param id ID del pago
     * @return Respuesta con el pago encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener pago por ID", description = "Obtiene un pago especifico por su ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pago encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @Parameter(description = "ID del pago") @PathVariable Long id) {
        
        log.debug("Obteniendo pago con ID: {}", id);
        
        try {
            PaymentResponse payment = paymentService.getPaymentById(id);
            ApiResponse<PaymentResponse> response = ApiResponse.success(payment);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener pago: {}", e.getMessage());
            ApiResponse<PaymentResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene un pago por ID de pedido
     * 
     * @param orderId ID del pedido
     * @return Respuesta con el pago encontrado
     */
    @GetMapping("/order/{orderId}")
    @Operation(summary = "Obtener pago por pedido", description = "Obtiene el pago asociado a un pedido especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pago encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(
            @Parameter(description = "ID del pedido") @PathVariable Long orderId) {
        
        log.debug("Obteniendo pago por pedido: {}", orderId);
        
        try {
            PaymentResponse payment = paymentService.getPaymentByOrderId(orderId);
            ApiResponse<PaymentResponse> response = ApiResponse.success(payment);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener pago: {}", e.getMessage());
            ApiResponse<PaymentResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene todos los pagos con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Respuesta con pagos paginados
     */
    @GetMapping
    @Operation(summary = "Obtener todos los pagos", description = "Obtiene todos los pagos con paginacion")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<PageResponse<PaymentResponse>>> getAllPayments(
            @Parameter(description = "Configuracion de paginacion") Pageable pageable) {
        
        log.debug("Obteniendo todos los pagos con paginacion: {}", pageable);
        
        Page<PaymentResponse> payments = paymentService.getAllPayments(pageable);
        PageResponse<PaymentResponse> pageResponse = PageResponse.of(payments);
        ApiResponse<PageResponse<PaymentResponse>> response = ApiResponse.success(pageResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pagos exitosos
     * 
     * @return Respuesta con pagos exitosos
     */
    @GetMapping("/successful")
    @Operation(summary = "Obtener pagos exitosos", description = "Obtiene todos los pagos exitosos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getSuccessfulPayments() {
        
        log.debug("Obteniendo pagos exitosos");
        
        List<PaymentResponse> payments = paymentService.getSuccessfulPayments();
        ApiResponse<List<PaymentResponse>> response = ApiResponse.success(payments);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pagos pendientes
     * 
     * @return Respuesta con pagos pendientes
     */
    @GetMapping("/pending")
    @Operation(summary = "Obtener pagos pendientes", description = "Obtiene todos los pagos pendientes")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPendingPayments() {
        
        log.debug("Obteniendo pagos pendientes");
        
        List<PaymentResponse> payments = paymentService.getPendingPayments();
        ApiResponse<List<PaymentResponse>> response = ApiResponse.success(payments);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pagos fallidos
     * 
     * @return Respuesta con pagos fallidos
     */
    @GetMapping("/failed")
    @Operation(summary = "Obtener pagos fallidos", description = "Obtiene todos los pagos fallidos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getFailedPayments() {
        
        log.debug("Obteniendo pagos fallidos");
        
        List<PaymentResponse> payments = paymentService.getFailedPayments();
        ApiResponse<List<PaymentResponse>> response = ApiResponse.success(payments);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pagos por metodo de pago
     * 
     * @param paymentMethod Metodo de pago
     * @return Respuesta con pagos del metodo especificado
     */
    @GetMapping("/method/{paymentMethod}")
    @Operation(summary = "Obtener pagos por metodo", description = "Obtiene todos los pagos de un metodo especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByMethod(
            @Parameter(description = "Metodo de pago") @PathVariable PaymentMethod paymentMethod) {
        
        log.debug("Obteniendo pagos por metodo: {}", paymentMethod);
        
        List<PaymentResponse> payments = paymentService.getPaymentsByMethod(paymentMethod);
        ApiResponse<List<PaymentResponse>> response = ApiResponse.success(payments);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pagos por rango de monto
     * 
     * @param minAmount Monto minimo
     * @param maxAmount Monto maximo
     * @return Respuesta con pagos en el rango de monto especificado
     */
    @GetMapping("/amount-range")
    @Operation(summary = "Obtener pagos por rango de monto", description = "Obtiene pagos en un rango de monto especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByAmountRange(
            @Parameter(description = "Monto minimo") @RequestParam BigDecimal minAmount,
            @Parameter(description = "Monto maximo") @RequestParam BigDecimal maxAmount) {
        
        log.debug("Obteniendo pagos por rango de monto: {} - {}", minAmount, maxAmount);
        
        List<PaymentResponse> payments = paymentService.getPaymentsByAmountRange(minAmount, maxAmount);
        ApiResponse<List<PaymentResponse>> response = ApiResponse.success(payments);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pagos por rango de fechas
     * 
     * @param startDate Fecha de inicio
     * @param endDate Fecha de fin
     * @return Respuesta con pagos en el rango de fechas especificado
     */
    @GetMapping("/date-range")
    @Operation(summary = "Obtener pagos por rango de fechas", description = "Obtiene pagos en un rango de fechas especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByDateRange(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.debug("Obteniendo pagos por rango de fechas: {} - {}", startDate, endDate);
        
        List<PaymentResponse> payments = paymentService.getPaymentsByDateRange(startDate, endDate);
        ApiResponse<List<PaymentResponse>> response = ApiResponse.success(payments);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene pagos por mesa
     * 
     * @param tableId ID de la mesa
     * @return Respuesta con pagos de la mesa especificada
     */
    @GetMapping("/table/{tableId}")
    @Operation(summary = "Obtener pagos por mesa", description = "Obtiene todos los pagos de una mesa especifica")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pagos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByTable(
            @Parameter(description = "ID de la mesa") @PathVariable Long tableId) {
        
        log.debug("Obteniendo pagos por mesa: {}", tableId);
        
        List<PaymentResponse> payments = paymentService.getPaymentsByTable(tableId);
        ApiResponse<List<PaymentResponse>> response = ApiResponse.success(payments);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE GESTION DE ESTADO ====================
    
    /**
     * Marca un pago como exitoso
     * 
     * @param id ID del pago
     * @param transactionId ID de transaccion del procesador de pagos
     * @return Respuesta con el pago actualizado
     */
    @PutMapping("/{id}/success")
    @Operation(summary = "Marcar pago como exitoso", description = "Marca un pago como exitoso")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pago marcado como exitoso"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> markPaymentAsSuccessful(
            @Parameter(description = "ID del pago") @PathVariable Long id,
            @Parameter(description = "ID de transaccion del procesador de pagos") @RequestParam String transactionId) {
        
        log.info("Marcando pago como exitoso con ID: {}", id);
        
        try {
            PaymentResponse payment = paymentService.markPaymentAsSuccessful(id, transactionId);
            ApiResponse<PaymentResponse> response = ApiResponse.success("Pago marcado como exitoso", payment);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al marcar pago como exitoso: {}", e.getMessage());
            ApiResponse<PaymentResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Marca un pago como fallido
     * 
     * @param id ID del pago
     * @param reason Razon del fallo
     * @return Respuesta con el pago actualizado
     */
    @PutMapping("/{id}/fail")
    @Operation(summary = "Marcar pago como fallido", description = "Marca un pago como fallido")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pago marcado como fallido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> markPaymentAsFailed(
            @Parameter(description = "ID del pago") @PathVariable Long id,
            @Parameter(description = "Razon del fallo") @RequestParam String reason) {
        
        log.info("Marcando pago como fallido con ID: {}", id);
        
        try {
            PaymentResponse payment = paymentService.markPaymentAsFailed(id, reason);
            ApiResponse<PaymentResponse> response = ApiResponse.success("Pago marcado como fallido", payment);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al marcar pago como fallido: {}", e.getMessage());
            ApiResponse<PaymentResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Marca un pago como pendiente
     * 
     * @param id ID del pago
     * @return Respuesta con el pago actualizado
     */
    @PutMapping("/{id}/pending")
    @Operation(summary = "Marcar pago como pendiente", description = "Marca un pago como pendiente")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Pago marcado como pendiente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    public ResponseEntity<ApiResponse<PaymentResponse>> markPaymentAsPending(
            @Parameter(description = "ID del pago") @PathVariable Long id) {
        
        log.info("Marcando pago como pendiente con ID: {}", id);
        
        try {
            PaymentResponse payment = paymentService.markPaymentAsPending(id);
            ApiResponse<PaymentResponse> response = ApiResponse.success("Pago marcado como pendiente", payment);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al marcar pago como pendiente: {}", e.getMessage());
            ApiResponse<PaymentResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE VALIDACION ====================
    
    /**
     * Verifica si un pago existe para un pedido
     * 
     * @param orderId ID del pedido
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/order/{orderId}")
    @Operation(summary = "Validar pago por pedido", description = "Verifica si un pago existe para un pedido")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> hasPaymentForOrder(
            @Parameter(description = "ID del pedido") @PathVariable Long orderId) {
        
        log.debug("Validando pago por pedido: {}", orderId);
        
        boolean hasPayment = paymentService.hasPaymentForOrder(orderId);
        ApiResponse<Boolean> response = ApiResponse.success(hasPayment);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verifica si un pago es exitoso
     * 
     * @param paymentId ID del pago
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/{paymentId}/successful")
    @Operation(summary = "Validar pago exitoso", description = "Verifica si un pago es exitoso")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> isPaymentSuccessful(
            @Parameter(description = "ID del pago") @PathVariable Long paymentId) {
        
        log.debug("Validando pago exitoso: {}", paymentId);
        
        boolean isSuccessful = paymentService.isPaymentSuccessful(paymentId);
        ApiResponse<Boolean> response = ApiResponse.success(isSuccessful);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de pagos por metodo
     * 
     * @return Respuesta con estadisticas por metodo
     */
    @GetMapping("/statistics/method")
    @Operation(summary = "Estadisticas por metodo", description = "Obtiene estadisticas de pagos por metodo")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getPaymentStatisticsByMethod() {
        
        log.debug("Obteniendo estadisticas de pagos por metodo");
        
        List<Object[]> statistics = paymentService.getPaymentStatisticsByMethod();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene estadisticas de pagos por dia
     * 
     * @return Respuesta con estadisticas por dia
     */
    @GetMapping("/statistics/daily")
    @Operation(summary = "Estadisticas por dia", description = "Obtiene estadisticas de pagos por dia")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getPaymentStatisticsByDay() {
        
        log.debug("Obteniendo estadisticas de pagos por dia");
        
        List<Object[]> statistics = paymentService.getPaymentStatisticsByDay();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el conteo de pagos exitosos
     * 
     * @return Respuesta con el conteo de pagos exitosos
     */
    @GetMapping("/statistics/successful-count")
    @Operation(summary = "Conteo de pagos exitosos", description = "Obtiene el numero de pagos exitosos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<Long>> getSuccessfulPaymentsCount() {
        
        log.debug("Obteniendo conteo de pagos exitosos");
        
        long count = paymentService.countSuccessfulPayments();
        ApiResponse<Long> response = ApiResponse.success(count);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el total de ingresos
     * 
     * @return Respuesta con el total de ingresos
     */
    @GetMapping("/statistics/total-revenue")
    @Operation(summary = "Total de ingresos", description = "Obtiene el total de ingresos")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Total obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalRevenue() {
        
        log.debug("Obteniendo total de ingresos");
        
        BigDecimal total = paymentService.getTotalRevenue();
        ApiResponse<BigDecimal> response = ApiResponse.success(total);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el total de ingresos por rango de fechas
     * 
     * @param startDate Fecha de inicio
     * @param endDate Fecha de fin
     * @return Respuesta con el total de ingresos en el rango de fechas
     */
    @GetMapping("/statistics/revenue-by-date-range")
    @Operation(summary = "Ingresos por rango de fechas", description = "Obtiene el total de ingresos en un rango de fechas")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Total obtenido exitosamente")
    })
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalRevenueByDateRange(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        log.debug("Obteniendo total de ingresos por rango de fechas: {} - {}", startDate, endDate);
        
        BigDecimal total = paymentService.getTotalRevenueByDateRange(startDate, endDate);
        ApiResponse<BigDecimal> response = ApiResponse.success(total);
        
        return ResponseEntity.ok(response);
    }
}
