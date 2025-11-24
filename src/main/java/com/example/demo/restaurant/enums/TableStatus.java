package com.example.demo.restaurant.enums;

/**
 * Enum que define los estados posibles de una mesa en el restaurante
 * 
 * Este enum es CRITICO para la logica de negocio ya que controla
 * cuando una mesa puede recibir nuevos clientes o pedidos. El estado
 * debe ser consistente para evitar conflictos en la gestion de mesas.
 * 
 * Estados disponibles:
 * - DISPONIBLE: Mesa libre para nuevos clientes
 * - OCUPADA: Mesa con clientes actualmente
 * - RESERVADA: Mesa reservada para un cliente especifico
 * - MANTENIMIENTO: Mesa fuera de servicio por mantenimiento
 */
public enum TableStatus {
    // Mesa disponible para nuevos clientes
    DISPONIBLE("DISPONIBLE", "Mesa disponible para nuevos clientes"),
    
    // Mesa ocupada con clientes actualmente
    OCUPADA("OCUPADA", "Mesa ocupada con clientes"),
    
    // Mesa reservada para un cliente especifico
    RESERVADA("RESERVADA", "Mesa reservada para un cliente especifico"),
    
    // Mesa en mantenimiento, no disponible
    MANTENIMIENTO("MANTENIMIENTO", "Mesa en mantenimiento, no disponible");
    
    // Codigo interno del estado (usado en base de datos)
    private final String code;
    
    // Descripcion legible del estado (usado en interfaz de usuario)
    private final String description;
    
    /**
     * Constructor del enum
     * 
     * @param code Codigo interno del estado
     * @param description Descripcion legible del estado
     */
    TableStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * Obtiene el codigo interno del estado
     * 
     * @return Codigo del estado
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Obtiene la descripcion legible del estado
     * 
     * @return Descripcion del estado
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Verifica si la mesa esta disponible para nuevos clientes
     * Solo el estado DISPONIBLE permite nuevos clientes
     * 
     * @return true si esta disponible, false en caso contrario
     */
    public boolean isAvailable() {
        return this == DISPONIBLE;
    }
    
    /**
     * Verifica si la mesa puede recibir pedidos
     * Las mesas OCUPADAS y RESERVADAS pueden recibir pedidos
     * 
     * @return true si puede recibir pedidos, false en caso contrario
     */
    public boolean canReceiveOrders() {
        return this == OCUPADA || this == RESERVADA;
    }
    
    /**
     * Verifica si la mesa puede ser liberada
     * Las mesas OCUPADAS y RESERVADAS pueden ser liberadas
     * 
     * @return true si puede ser liberada, false en caso contrario
     */
    public boolean canBeFreed() {
        return this == OCUPADA || this == RESERVADA;
    }
}
