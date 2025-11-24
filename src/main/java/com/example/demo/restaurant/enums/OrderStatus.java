package com.example.demo.restaurant.enums;

/**
 * Enum que define los estados del ciclo de vida de un pedido
 * 
 * Este enum es CRITICO para el flujo de trabajo del restaurante ya que
 * controla el progreso de cada pedido desde que se solicita hasta que
 * se entrega. Los estados deben seguir un flujo logico y ser inmutables
 * una vez que se alcanza un estado final.
 * 
 * Flujo de estados:
 * SOLICITADO -> EN_PREPARACION -> LISTO -> SERVIDO -> ENTREGADO
 * 
 * Estados finales: ENTREGADO, CANCELADO
 */
public enum OrderStatus {
    // Pedido solicitado por el cliente (estado inicial)
    SOLICITADO("SOLICITADO", "Pedido solicitado por el cliente"),
    
    // Pedido en preparacion en cocina
    EN_PREPARACION("EN_PREPARACION", "Pedido en preparacion en cocina"),
    
    // Pedido listo para servir
    LISTO("LISTO", "Pedido listo para servir"),
    
    // Pedido servido al cliente
    SERVIDO("SERVIDO", "Pedido servido al cliente"),
    
    // Pedido entregado y confirmado (estado final)
    ENTREGADO("ENTREGADO", "Pedido entregado y confirmado"),
    
    // Pedido cancelado (estado final)
    CANCELADO("CANCELADO", "Pedido cancelado");
    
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
    OrderStatus(String code, String description) {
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
     * Verifica si el pedido esta en un estado final
     * Los estados finales son ENTREGADO y CANCELADO
     * 
     * @return true si es estado final, false en caso contrario
     */
    public boolean isFinalState() {
        return this == ENTREGADO || this == CANCELADO;
    }
    
    /**
     * Verifica si el pedido puede ser modificado
     * Solo los pedidos SOLICITADO y EN_PREPARACION pueden modificarse
     * 
     * @return true si puede ser modificado, false en caso contrario
     */
    public boolean canBeModified() {
        return this == SOLICITADO || this == EN_PREPARACION;
    }
    
    /**
     * Verifica si el pedido puede ser cancelado
     * Solo los pedidos SOLICITADO y EN_PREPARACION pueden cancelarse
     * 
     * @return true si puede ser cancelado, false en caso contrario
     */
    public boolean canBeCancelled() {
        return this == SOLICITADO || this == EN_PREPARACION;
    }
    
    /**
     * Obtiene el siguiente estado valido en el flujo
     * Define la secuencia logica de estados del pedido
     * 
     * @return Siguiente estado valido o null si es estado final
     */
    public OrderStatus getNextValidStatus() {
        return switch (this) {
            case SOLICITADO -> EN_PREPARACION;
            case EN_PREPARACION -> LISTO;
            case LISTO -> SERVIDO;
            case SERVIDO -> ENTREGADO;
            default -> null; // Estados finales no tienen siguiente estado
        };
    }
}
