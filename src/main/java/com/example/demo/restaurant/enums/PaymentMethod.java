package com.example.demo.restaurant.enums;

/**
 * Enum que define los metodos de pago disponibles en el restaurante
 * 
 * Este enum es CRITICO para el procesamiento de pagos ya que cada metodo
 * requiere validaciones especificas y configuraciones de seguridad apropiadas.
 * Los metodos digitales necesitan validacion adicional mientras que el efectivo
 * es mas directo.
 * 
 * Metodos disponibles:
 * - EFECTIVO: Pago directo en efectivo
 * - TARJETA_CREDITO: Pago con tarjeta de credito
 * - TARJETA_DEBITO: Pago con tarjeta de debito
 * - QR: Pago mediante codigo QR
 * - TRANSFERENCIA: Transferencia bancaria
 */
public enum PaymentMethod {
    // Pago directo en efectivo (no requiere validacion adicional)
    EFECTIVO("EFECTIVO", "Pago en efectivo"),
    
    // Pago con tarjeta de credito (requiere validacion)
    TARJETA_CREDITO("TARJETA_CREDITO", "Pago con tarjeta de credito"),
    
    // Pago con tarjeta de debito (requiere validacion)
    TARJETA_DEBITO("TARJETA_DEBITO", "Pago con tarjeta de debito"),
    
    // Pago mediante codigo QR (metodo digital)
    QR("QR", "Pago mediante codigo QR"),
    
    // Transferencia bancaria (requiere validacion)
    TRANSFERENCIA("TRANSFERENCIA", "Transferencia bancaria");
    
    // Codigo interno del metodo de pago (usado en base de datos)
    private final String code;
    
    // Descripcion legible del metodo de pago (usado en interfaz de usuario)
    private final String description;
    
    /**
     * Constructor del enum
     * 
     * @param code Codigo interno del metodo de pago
     * @param description Descripcion legible del metodo de pago
     */
    PaymentMethod(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * Obtiene el codigo interno del metodo de pago
     * 
     * @return Codigo del metodo de pago
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Obtiene la descripcion legible del metodo de pago
     * 
     * @return Descripcion del metodo de pago
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Verifica si el metodo requiere validacion adicional
     * Los metodos digitales como tarjetas y transferencias requieren validacion
     * 
     * @return true si requiere validacion, false en caso contrario
     */
    public boolean requiresValidation() {
        return this == TARJETA_CREDITO || this == TARJETA_DEBITO || this == TRANSFERENCIA;
    }
    
    /**
     * Verifica si el metodo es digital
     * Los metodos digitales incluyen tarjetas, QR y transferencias
     * 
     * @return true si es digital, false en caso contrario
     */
    public boolean isDigital() {
        return this == TARJETA_CREDITO || this == TARJETA_DEBITO || this == QR || this == TRANSFERENCIA;
    }
}
