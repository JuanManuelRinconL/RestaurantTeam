package com.example.demo.restaurant.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de respuesta para detalles de pedido
 * 
 * Esta clase es CRITICA para la gestion de detalles de pedidos ya que
 * incluye informacion completa del plato y calculos para facilitar
 * la gestion de pedidos. Proporciona informacion detallada y util para
 * el frontend y operaciones del restaurante.
 * 
 * Caracteristicas principales:
 * - Informacion basica del detalle (cantidad, precio, subtotal)
 * - Informacion completa del plato asociado
 * - Instrucciones especiales del cliente
 * - Metodos de conveniencia para el frontend
 * - Formateo de precios y subtotales
 * - Estados de disponibilidad del plato
 * - Colores de estado para interfaz grafica
 * - Validaciones de instrucciones especiales
 * 
 * Uso: Se utiliza en respuestas de endpoints que devuelven informacion de detalles de pedidos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {
    
    // Identificador unico del detalle
    private Long id;
    
    // Cantidad del plato solicitado
    private Integer quantity;
    
    // Precio unitario del plato al momento del pedido
    private BigDecimal unitPrice;
    
    // Subtotal calculado (cantidad * precio unitario)
    private BigDecimal subtotal;
    
    // Instrucciones especiales del cliente para este plato
    private String specialInstructions;
    
    // Timestamp de creacion del detalle
    private LocalDateTime createdAt;
    
    // Timestamp de ultima actualizacion
    private LocalDateTime updatedAt;
    
    // ==================== INFORMACION DEL PLATO ====================
    
    // ID del plato asociado
    private Long dishId;
    
    // Nombre del plato
    private String dishName;
    
    // Tipo del plato
    private String dishType;
    
    // Estado de disponibilidad del plato
    private Boolean dishAvailable;
    
    // ==================== METODOS DE CONVENIENCIA ====================
    
    /**
     * Obtiene el subtotal formateado para mostrar en el frontend
     * 
     * @return Subtotal formateado con simbolo de moneda
     */
    public String getSubtotalFormatted() {
        return subtotal != null ? String.format("$%.2f", subtotal) : "$0.00";
    }
    
    /**
     * Obtiene el precio unitario formateado para mostrar en el frontend
     * 
     * @return Precio unitario formateado con simbolo de moneda
     */
    public String getUnitPriceFormatted() {
        return unitPrice != null ? String.format("$%.2f", unitPrice) : "$0.00";
    }
    
    /**
     * Verifica si el detalle tiene instrucciones especiales
     * 
     * @return true si tiene instrucciones especiales, false en caso contrario
     */
    public boolean hasSpecialInstructions() {
        return specialInstructions != null && !specialInstructions.trim().isEmpty();
    }
    
    /**
     * Obtiene el estado de disponibilidad del plato como texto
     * 
     * @return Estado de disponibilidad en texto
     */
    public String getDishStatus() {
        return dishAvailable ? "Disponible" : "No disponible";
    }
    
    /**
     * Obtiene el color asociado al estado de disponibilidad del plato
     * 
     * @return Color en formato string para CSS
     */
    public String getDishStatusColor() {
        return dishAvailable ? "green" : "red";
    }
}
