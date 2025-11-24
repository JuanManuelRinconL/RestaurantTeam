package com.example.demo.restaurant.enums;

/**
 * Enum que define los tipos de platos disponibles en el menu
 * 
 * Este enum es CRITICO para la gestion del menu ya que el tipo afecta
 * la preparacion, tiempo de coccion y asignacion de cocineros especializados.
 * Cada tipo tiene caracteristicas especificas que influyen en la logica de negocio.
 * 
 * Tipos disponibles:
 * - SOLIDO: Plato solido general
 * - LIQUIDO: Bebida o liquido
 * - POSTRE: Postre o dulce
 * - ENTRADA: Entrada o aperitivo
 * - PRINCIPAL: Plato principal
 * - ACOMPANAMIENTO: Acompanamiento o guarnicion
 */
public enum DishType {
    // Plato solido general
    SOLIDO("SOLIDO", "Plato solido"),
    
    // Bebida o liquido
    LIQUIDO("LIQUIDO", "Bebida o liquido"),
    
    // Postre o dulce
    POSTRE("POSTRE", "Postre o dulce"),
    
    // Entrada o aperitivo
    ENTRADA("ENTRADA", "Entrada o aperitivo"),
    
    // Plato principal
    PRINCIPAL("PRINCIPAL", "Plato principal"),
    
    // Acompanamiento o guarnicion
    ACOMPANAMIENTO("ACOMPANAMIENTO", "Acompanamiento o guarnicion");
    
    // Codigo interno del tipo de plato (usado en base de datos)
    private final String code;
    
    // Descripcion legible del tipo de plato (usado en interfaz de usuario)
    private final String description;
    
    /**
     * Constructor del enum
     * 
     * @param code Codigo interno del tipo de plato
     * @param description Descripcion legible del tipo de plato
     */
    DishType(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * Obtiene el codigo interno del tipo de plato
     * 
     * @return Codigo del tipo de plato
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Obtiene la descripcion legible del tipo de plato
     * 
     * @return Descripcion del tipo de plato
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Verifica si el plato es una bebida
     * Solo el tipo LIQUIDO se considera bebida
     * 
     * @return true si es bebida, false en caso contrario
     */
    public boolean isBeverage() {
        return this == LIQUIDO;
    }
    
    /**
     * Verifica si el plato requiere coccion
     * Los platos PRINCIPAL, ENTRADA y ACOMPANAMIENTO requieren coccion
     * 
     * @return true si requiere coccion, false en caso contrario
     */
    public boolean requiresCooking() {
        return this == PRINCIPAL || this == ENTRADA || this == ACOMPANAMIENTO;
    }
    
    /**
     * Obtiene el tiempo estimado de preparacion en minutos
     * Cada tipo de plato tiene un tiempo de preparacion promedio diferente
     * 
     * @return Tiempo estimado en minutos
     */
    public int getEstimatedPreparationTime() {
        return switch (this) {
            case LIQUIDO -> 2;           // Bebidas son rapidas
            case POSTRE -> 5;            // Postres son rapidos
            case ENTRADA -> 10;          // Entradas son moderadas
            case ACOMPANAMIENTO -> 15;   // Acompanamientos son moderados
            case PRINCIPAL -> 25;        // Platos principales toman mas tiempo
            case SOLIDO -> 20;           // Platos solidos generales
        };
    }
}
