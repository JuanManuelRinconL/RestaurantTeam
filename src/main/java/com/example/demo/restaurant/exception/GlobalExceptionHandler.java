package com.example.demo.restaurant.exception;

import com.example.demo.restaurant.dto.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para el sistema de restaurante
 * 
 * Esta clase es CRITICA para el manejo de errores del restaurante ya que
 * proporciona un punto centralizado para capturar y manejar todas las
 * excepciones del sistema. Convierte excepciones en respuestas HTTP
 * apropiadas con informacion detallada para el frontend.
 * 
 * Caracteristicas principales:
 * - Manejo centralizado de todas las excepciones
 * - Respuestas HTTP apropiadas para cada tipo de error
 * - Logging detallado para debugging
 * - Informacion de error estructurada
 * - Soporte para validaciones de Bean Validation
 * - Manejo de excepciones de base de datos
 * - Respuestas consistentes para el frontend
 * 
 * Uso: Se utiliza automaticamente por Spring para manejar excepciones
 */
// @RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    // ==================== MANEJO DE EXCEPCIONES DEL SISTEMA ====================
    
    /**
     * Maneja excepciones de usuarios no encontrados
     * 
     * @param ex Excepcion de usuario no encontrado
     * @param request Request web actual
     * @return Respuesta HTTP 404 con detalles del error
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleUserNotFoundException(
            UserNotFoundException ex, WebRequest request) {
        
        log.error("Usuario no encontrado: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * Maneja excepciones de usuarios duplicados
     * 
     * @param ex Excepcion de usuario duplicado
     * @param request Request web actual
     * @return Respuesta HTTP 409 con detalles del error
     */
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleUserAlreadyExistsException(
            UserAlreadyExistsException ex, WebRequest request) {
        
        log.error("Usuario ya existe: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
    
    /**
     * Maneja excepciones de mesas no encontradas
     * 
     * @param ex Excepcion de mesa no encontrada
     * @param request Request web actual
     * @return Respuesta HTTP 404 con detalles del error
     */
    @ExceptionHandler(TableNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleTableNotFoundException(
            TableNotFoundException ex, WebRequest request) {
        
        log.error("Mesa no encontrada: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * Maneja excepciones de mesas duplicadas
     * 
     * @param ex Excepcion de mesa duplicada
     * @param request Request web actual
     * @return Respuesta HTTP 409 con detalles del error
     */
    @ExceptionHandler(TableAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleTableAlreadyExistsException(
            TableAlreadyExistsException ex, WebRequest request) {
        
        log.error("Mesa ya existe: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
    
    /**
     * Maneja excepciones de platos no encontrados
     * 
     * @param ex Excepcion de plato no encontrado
     * @param request Request web actual
     * @return Respuesta HTTP 404 con detalles del error
     */
    @ExceptionHandler(DishNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleDishNotFoundException(
            DishNotFoundException ex, WebRequest request) {
        
        log.error("Plato no encontrado: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * Maneja excepciones de platos duplicados
     * 
     * @param ex Excepcion de plato duplicado
     * @param request Request web actual
     * @return Respuesta HTTP 409 con detalles del error
     */
    @ExceptionHandler(DishAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleDishAlreadyExistsException(
            DishAlreadyExistsException ex, WebRequest request) {
        
        log.error("Plato ya existe: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
    
    /**
     * Maneja excepciones de pedidos no encontrados
     * 
     * @param ex Excepcion de pedido no encontrado
     * @param request Request web actual
     * @return Respuesta HTTP 404 con detalles del error
     */
    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleOrderNotFoundException(
            OrderNotFoundException ex, WebRequest request) {
        
        log.error("Pedido no encontrado: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * Maneja excepciones de pagos no encontrados
     * 
     * @param ex Excepcion de pago no encontrado
     * @param request Request web actual
     * @return Respuesta HTTP 404 con detalles del error
     */
    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handlePaymentNotFoundException(
            PaymentNotFoundException ex, WebRequest request) {
        
        log.error("Pago no encontrado: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * Maneja excepciones de operaciones invalidas
     * 
     * @param ex Excepcion de operacion invalida
     * @param request Request web actual
     * @return Respuesta HTTP 400 con detalles del error
     */
    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidOperationException(
            InvalidOperationException ex, WebRequest request) {
        
        log.error("Operacion invalida: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Maneja excepciones generales del sistema de restaurante
     * 
     * @param ex Excepcion general del sistema
     * @param request Request web actual
     * @return Respuesta HTTP 500 con detalles del error
     */
    @ExceptionHandler(RestaurantException.class)
    public ResponseEntity<ApiResponse<Void>> handleRestaurantException(
            RestaurantException ex, WebRequest request) {
        
        log.error("Error del sistema de restaurante: {}", ex.getMessage(), ex);
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), ex.getErrorCode());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    // ==================== MANEJO DE EXCEPCIONES DE VALIDACION ====================
    
    /**
     * Maneja excepciones de validacion de Bean Validation
     * 
     * @param ex Excepcion de validacion
     * @param request Request web actual
     * @return Respuesta HTTP 400 con detalles de validacion
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        log.error("Error de validacion: {}", ex.getMessage());
        
        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.put(fieldName, errorMessage);
        });
        
        String errorMessage = "Los datos de entrada no son validos: " + validationErrors.toString();
        ApiResponse<Void> response = ApiResponse.error(errorMessage, "VALIDATION_ERROR");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    // ==================== MANEJO DE EXCEPCIONES DE SPRING ====================
    
    /**
     * Maneja excepciones de argumentos ilegales
     * 
     * @param ex Excepcion de argumento ilegal
     * @param request Request web actual
     * @return Respuesta HTTP 400 con detalles del error
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        log.error("Argumento ilegal: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), "ILLEGAL_ARGUMENT");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Maneja excepciones de estado ilegal
     * 
     * @param ex Excepcion de estado ilegal
     * @param request Request web actual
     * @return Respuesta HTTP 400 con detalles del error
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalStateException(
            IllegalStateException ex, WebRequest request) {
        
        log.error("Estado ilegal: {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), "ILLEGAL_STATE");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    // ==================== MANEJO DE EXCEPCIONES GENERALES ====================
    
    /**
     * Maneja excepciones no controladas
     * 
     * @param ex Excepcion no controlada
     * @param request Request web actual
     * @return Respuesta HTTP 500 con detalles del error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(
            Exception ex, WebRequest request) {
        
        log.error("Error no controlado: {}", ex.getMessage(), ex);
        ApiResponse<Void> response = ApiResponse.error("Ha ocurrido un error inesperado", "INTERNAL_ERROR");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}