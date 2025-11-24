package com.example.demo.restaurant.enums;

/**
 * Enum que define los roles de usuario en el sistema de restaurante
 * 
 * Este enum es CRITICO para la seguridad del sistema ya que define
 * que acciones puede realizar cada tipo de usuario. Los roles deben
 * coincidir exactamente con los permisos definidos en Spring Security.
 * 
 * Roles disponibles:
 * - CLIENTE: Puede hacer pedidos y ver el menu
 * - MESERO: Puede crear pedidos y gestionar mesas
 * - CHEF: Puede actualizar estados de pedidos y gestionar menu
 * - ADMIN: Tiene acceso completo al sistema
 */
public enum UserRole {
    // Cliente del restaurante - puede hacer pedidos y ver menu
    CLIENTE("CLIENTE", "Cliente del restaurante"),
    
    // Mesero que atiende mesas - puede crear pedidos en nombre de clientes
    MESERO("MESERO", "Mesero que atiende mesas"),
    
    // Chef que prepara pedidos - puede actualizar estados y gestionar menu
    CHEF("CHEF", "Chef que prepara pedidos"),
    
    // Administrador del sistema - acceso completo
    ADMIN("ADMIN", "Administrador del sistema");
    
    // Codigo interno del rol (usado en base de datos y seguridad)
    private final String code;
    
    // Descripcion legible del rol (usado en interfaz de usuario)
    private final String description;
    
    /**
     * Constructor del enum
     * 
     * @param code Codigo interno del rol
     * @param description Descripcion legible del rol
     */
    UserRole(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * Obtiene el codigo interno del rol
     * 
     * @return Codigo del rol
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Obtiene la descripcion legible del rol
     * 
     * @return Descripcion del rol
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Verifica si el rol tiene permisos de administracion
     * Solo el rol ADMIN tiene permisos completos del sistema
     * 
     * @return true si es administrador, false en caso contrario
     */
    public boolean isAdmin() {
        return this == ADMIN;
    }
    
    /**
     * Verifica si el rol puede gestionar pedidos
     * Los meseros, chefs y administradores pueden gestionar pedidos
     * 
     * @return true si puede gestionar pedidos, false en caso contrario
     */
    public boolean canManageOrders() {
        return this == MESERO || this == CHEF || this == ADMIN;
    }
    
    /**
     * Verifica si el rol puede gestionar el menu
     * Solo los chefs y administradores pueden modificar el menu
     * 
     * @return true si puede gestionar menu, false en caso contrario
     */
    public boolean canManageMenu() {
        return this == CHEF || this == ADMIN;
    }
}
