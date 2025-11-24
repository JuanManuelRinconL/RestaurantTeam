package com.example.demo.restaurant.service;

import com.example.demo.restaurant.dto.request.CreateOrderRequest;
import com.example.demo.restaurant.dto.request.UpdateOrderStatusRequest;
import com.example.demo.restaurant.dto.response.OrderResponse;
import com.example.demo.restaurant.entity.*;
import com.example.demo.restaurant.enums.OrderStatus;
import com.example.demo.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para la gestion de pedidos
 * 
 * Este servicio es CRITICO para la gestion de pedidos del restaurante ya que
 * incluye toda la logica de negocio para operaciones de pedidos, validaciones
 * de estado y gestion del flujo de trabajo. Proporciona metodos transaccionales
 * para mantener la integridad de los datos de pedidos.
 * 
 * Caracteristicas principales:
 * - Operaciones CRUD completas para pedidos
 * - Validaciones de negocio y estado
 * - Gestion del flujo de trabajo de pedidos
 * - Calculo automatico de totales
 * - Validaciones de disponibilidad de platos
 * - Paginacion para consultas grandes
 * - Transacciones para integridad de datos
 * - Logging para auditoria
 * 
 * Uso: Se utiliza en controladores para operaciones de gestion de pedidos
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderService {
    
    // Repositorio para operaciones de base de datos de pedidos
    private final OrderRepository orderRepository;
    
    // Repositorio para operaciones de detalles de pedidos
    private final OrderDetailRepository orderDetailRepository;
    
    // Repositorio para operaciones de platos
    private final DishRepository dishRepository;
    
    // Repositorio para operaciones de mesas
    private final TableRepository tableRepository;
    
    // Repositorio para operaciones de usuarios
    private final UserRepository userRepository;
    
    // ==================== METODOS DE CREACION ====================
    
    /**
     * Crea un nuevo pedido en el sistema
     * 
     * Este metodo es CRITICO para la gestion de pedidos ya que valida la
     * disponibilidad de platos, mesa y mesero, y calcula automaticamente
     * los totales del pedido.
     * 
     * @param request DTO con los datos del pedido a crear
     * @return OrderResponse con los datos del pedido creado
     * @throws IllegalArgumentException si hay problemas de validacion
     */
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creando nuevo pedido para mesa: {}", request.getTableId());
        
        // Validar que la mesa existe y esta disponible
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new IllegalArgumentException("Mesa no encontrada con ID: " + request.getTableId()));
        
        if (!table.getStatus().canReceiveOrders()) {
            throw new IllegalArgumentException("La mesa no puede recibir pedidos en su estado actual: " + table.getStatus());
        }
        
        // Validar que no hay pedidos activos en la mesa
        if (orderRepository.findActiveOrderByTableId(request.getTableId()).isPresent()) {
            throw new IllegalArgumentException("La mesa ya tiene un pedido activo");
        }
        
        // Validar cliente si se proporciona
        User client = null;
        if (request.getClientId() != null) {
            client = userRepository.findById(request.getClientId())
                    .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado con ID: " + request.getClientId()));
            
            if (!client.getRole().name().equals("CLIENTE")) {
                throw new IllegalArgumentException("El usuario no es un cliente: " + request.getClientId());
            }
        }
        
        // Obtener mesero asignado a la mesa
        User waiter = table.getAssignedWaiter();
        if (waiter == null) {
            throw new IllegalArgumentException("La mesa no tiene mesero asignado");
        }
        
        // Crear entidad pedido
        Order order = Order.builder()
                .table(table)
                .client(client)
                .waiter(waiter)
                .notes(request.getNotes())
                .status(OrderStatus.SOLICITADO)
                .build();
        
        // Guardar pedido
        Order savedOrder = orderRepository.save(order);
        
        // Crear detalles del pedido
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (var detailRequest : request.getOrderDetails()) {
            // Validar que el plato existe y esta disponible
            Dish dish = dishRepository.findById(detailRequest.getDishId())
                    .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado con ID: " + detailRequest.getDishId()));
            
            if (!dish.getIsAvailable()) {
                throw new IllegalArgumentException("El plato no esta disponible: " + dish.getName());
            }
            
            // Crear detalle del pedido
            OrderDetail orderDetail = OrderDetail.builder()
                    .order(savedOrder)
                    .dish(dish)
                    .quantity(detailRequest.getQuantity())
                    .unitPrice(dish.getPrice())
                    .specialInstructions(detailRequest.getSpecialInstructions())
                    .build();
            
            // Calcular subtotal
            orderDetail.updateSubtotal();
            totalAmount = totalAmount.add(orderDetail.getSubtotal());
            
            // Guardar detalle
            orderDetailRepository.save(orderDetail);
        }
        
        // Actualizar total del pedido
        savedOrder.setTotalAmount(totalAmount);
        savedOrder = orderRepository.save(savedOrder);
        
        log.info("Pedido creado exitosamente con ID: {}", savedOrder.getId());
        
        return mapToOrderResponse(savedOrder);
    }
    
    // ==================== METODOS DE CONSULTA ====================
    
    /**
     * Obtiene un pedido por su ID
     * 
     * @param id ID del pedido a buscar
     * @return OrderResponse con los datos del pedido
     * @throws IllegalArgumentException si el pedido no existe
     */
    public OrderResponse getOrderById(Long id) {
        log.debug("Buscando pedido por ID: {}", id);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + id));
        
        return mapToOrderResponse(order);
    }
    
    /**
     * Obtiene todos los pedidos con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Page con pedidos paginados
     */
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        log.debug("Obteniendo todos los pedidos con paginacion: {}", pageable);
        
        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(this::mapToOrderResponse);
    }
    
    /**
     * Obtiene pedidos activos (no finalizados)
     * 
     * @return Lista de pedidos activos
     */
    public List<OrderResponse> getActiveOrders() {
        log.debug("Obteniendo pedidos activos");
        
        List<Order> orders = orderRepository.findActiveOrders();
        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }
    
    /**
     * Obtiene pedidos por estado
     * 
     * @param status Estado del pedido a buscar
     * @return Lista de pedidos con el estado especificado
     */
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        log.debug("Obteniendo pedidos por estado: {}", status);
        
        List<Order> orders = orderRepository.findByStatus(status);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }
    
    /**
     * Obtiene pedidos por mesa
     * 
     * @param tableId ID de la mesa
     * @return Lista de pedidos de la mesa especificada
     */
    public List<OrderResponse> getOrdersByTable(Long tableId) {
        log.debug("Obteniendo pedidos por mesa: {}", tableId);
        
        List<Order> orders = orderRepository.findByTableId(tableId);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }
    
    /**
     * Obtiene pedidos por cliente
     * 
     * @param clientId ID del cliente
     * @return Lista de pedidos del cliente especificado
     */
    public List<OrderResponse> getOrdersByClient(Long clientId) {
        log.debug("Obteniendo pedidos por cliente: {}", clientId);
        
        List<Order> orders = orderRepository.findByClientId(clientId);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }
    
    /**
     * Obtiene pedidos por mesero
     * 
     * @param waiterId ID del mesero
     * @return Lista de pedidos del mesero especificado
     */
    public List<OrderResponse> getOrdersByWaiter(Long waiterId) {
        log.debug("Obteniendo pedidos por mesero: {}", waiterId);
        
        List<Order> orders = orderRepository.findByWaiterId(waiterId);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }
    
    /**
     * Obtiene pedidos por rango de fechas
     * 
     * @param startDate Fecha de inicio
     * @param endDate Fecha de fin
     * @return Lista de pedidos en el rango de fechas especificado
     */
    public List<OrderResponse> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Obteniendo pedidos por rango de fechas: {} - {}", startDate, endDate);
        
        List<Order> orders = orderRepository.findOrdersByDateRange(startDate, endDate);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }
    
    // ==================== METODOS DE ACTUALIZACION ====================
    
    /**
     * Actualiza el estado de un pedido
     * 
     * Este metodo es CRITICO para la gestion del flujo de trabajo ya que
     * valida las transiciones de estado permitidas y actualiza el pedido.
     * 
     * @param id ID del pedido a actualizar
     * @param request DTO con el nuevo estado
     * @return OrderResponse con los datos del pedido actualizado
     * @throws IllegalArgumentException si el pedido no existe o la transicion no es valida
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request) {
        log.info("Actualizando estado del pedido con ID: {} a {}", id, request.getStatus());
        
        // Buscar pedido existente
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + id));
        
        // Validar transicion de estado
        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();
        
        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new IllegalArgumentException("Transicion de estado no valida: " + currentStatus + " -> " + newStatus);
        }
        
        // Actualizar estado
        order.setStatus(newStatus);
        
        // Agregar notas si se proporcionan
        if (request.getNotes() != null && !request.getNotes().trim().isEmpty()) {
            String currentNotes = order.getNotes() != null ? order.getNotes() : "";
            order.setNotes(currentNotes + "\n" + request.getNotes());
        }
        
        // Guardar cambios
        Order updatedOrder = orderRepository.save(order);
        log.info("Estado del pedido actualizado exitosamente con ID: {}", id);
        
        return mapToOrderResponse(updatedOrder);
    }
    
    /**
     * Avanza el pedido al siguiente estado valido
     * 
     * @param id ID del pedido
     * @return OrderResponse con los datos del pedido actualizado
     * @throws IllegalArgumentException si el pedido no existe o no puede avanzar
     */
    @Transactional
    public OrderResponse advanceOrderStatus(Long id) {
        log.info("Avanzando estado del pedido con ID: {}", id);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + id));
        
        try {
            order.advanceToNextStatus();
            Order updatedOrder = orderRepository.save(order);
            log.info("Estado del pedido avanzado exitosamente con ID: {}", id);
            return mapToOrderResponse(updatedOrder);
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("No se puede avanzar el pedido desde el estado: " + order.getStatus());
        }
    }
    
    /**
     * Cancela un pedido
     * 
     * @param id ID del pedido a cancelar
     * @return OrderResponse con los datos del pedido cancelado
     * @throws IllegalArgumentException si el pedido no existe o no puede ser cancelado
     */
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        log.info("Cancelando pedido con ID: {}", id);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado con ID: " + id));
        
        try {
            order.cancel();
            Order updatedOrder = orderRepository.save(order);
            log.info("Pedido cancelado exitosamente con ID: {}", id);
            return mapToOrderResponse(updatedOrder);
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("No se puede cancelar el pedido en el estado: " + order.getStatus());
        }
    }
    
    // ==================== METODOS DE VALIDACION ====================
    
    /**
     * Verifica si una mesa tiene pedidos activos
     * 
     * @param tableId ID de la mesa
     * @return true si la mesa tiene pedidos activos, false en caso contrario
     */
    public boolean hasActiveOrders(Long tableId) {
        return orderRepository.hasActiveOrders(tableId);
    }
    
    /**
     * Verifica si un cliente tiene pedidos activos
     * 
     * @param clientId ID del cliente
     * @return true si el cliente tiene pedidos activos, false en caso contrario
     */
    public boolean hasActiveOrdersByClient(Long clientId) {
        return orderRepository.hasActiveOrdersByClient(clientId);
    }
    
    /**
     * Verifica si un mesero tiene pedidos activos
     * 
     * @param waiterId ID del mesero
     * @return true si el mesero tiene pedidos activos, false en caso contrario
     */
    public boolean hasActiveOrdersByWaiter(Long waiterId) {
        return orderRepository.hasActiveOrdersByWaiter(waiterId);
    }
    
    // ==================== METODOS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de pedidos por estado
     * 
     * @return Lista de estadisticas por estado
     */
    public List<Object[]> getOrderStatisticsByStatus() {
        log.debug("Obteniendo estadisticas de pedidos por estado");
        return orderRepository.getOrderStatisticsByStatus();
    }
    
    /**
     * Obtiene estadisticas de pedidos por dia
     * 
     * @return Lista de estadisticas por dia
     */
    public List<Object[]> getOrderStatisticsByDay() {
        log.debug("Obteniendo estadisticas de pedidos por dia");
        return orderRepository.getOrderStatisticsByDay();
    }
    
    /**
     * Cuenta pedidos activos
     * 
     * @return Cantidad de pedidos activos
     */
    public long countActiveOrders() {
        return orderRepository.countActiveOrders();
    }
    
    /**
     * Cuenta pedidos completados
     * 
     * @return Cantidad de pedidos completados
     */
    public long countCompletedOrders() {
        return orderRepository.countCompletedOrders();
    }
    
    /**
     * Obtiene el total de ventas
     * 
     * @return Total de ventas
     */
    public BigDecimal getTotalSales() {
        return orderRepository.getTotalSales();
    }
    
    // ==================== METODOS PRIVADOS ====================
    
    /**
     * Valida si una transicion de estado es valida
     * 
     * @param currentStatus Estado actual
     * @param newStatus Nuevo estado
     * @return true si la transicion es valida, false en caso contrario
     */
    private boolean isValidStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        return switch (currentStatus) {
            case SOLICITADO -> newStatus == OrderStatus.EN_PREPARACION || newStatus == OrderStatus.CANCELADO;
            case EN_PREPARACION -> newStatus == OrderStatus.LISTO || newStatus == OrderStatus.CANCELADO;
            case LISTO -> newStatus == OrderStatus.SERVIDO || newStatus == OrderStatus.CANCELADO;
            case SERVIDO -> newStatus == OrderStatus.ENTREGADO || newStatus == OrderStatus.CANCELADO;
            case ENTREGADO, CANCELADO -> false; // Estados finales
        };
    }
    
    /**
     * Mapea una entidad Order a OrderResponse
     * 
     * @param order Entidad Order a mapear
     * @return OrderResponse mapeado
     */
    private OrderResponse mapToOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .notes(order.getNotes())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .clientId(order.getClient() != null ? order.getClient().getId() : null)
                .clientName(order.getClient() != null ? order.getClient().getFullName() : null)
                .waiterId(order.getWaiter() != null ? order.getWaiter().getId() : null)
                .waiterName(order.getWaiter() != null ? order.getWaiter().getFullName() : null)
                .tableId(order.getTable() != null ? order.getTable().getId() : null)
                .tableNumber(order.getTable() != null ? order.getTable().getTableNumber() : null)
                .orderDetails(null) // TODO: Implementar cuando se agregue la relacion con detalles
                .paymentId(null) // TODO: Implementar cuando se agregue la relacion con pagos
                .paymentStatus(null) // TODO: Implementar cuando se agregue la relacion con pagos
                .build();
    }
}
