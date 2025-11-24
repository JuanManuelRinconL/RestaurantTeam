package com.example.demo.restaurant.service;

import com.example.demo.restaurant.dto.request.CreateDishRequest;
import com.example.demo.restaurant.dto.request.UpdateDishRequest;
import com.example.demo.restaurant.dto.response.DishResponse;
import com.example.demo.restaurant.entity.Dish;
import com.example.demo.restaurant.enums.DishType;
import com.example.demo.restaurant.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio para la gestion de platos
 * 
 * Este servicio es CRITICO para la gestion del menu del restaurante ya que
 * incluye toda la logica de negocio para operaciones de platos, validaciones
 * de precios y gestion de disponibilidad. Proporciona metodos transaccionales
 * para mantener la integridad de los datos del menu.
 * 
 * Caracteristicas principales:
 * - Operaciones CRUD completas para platos
 * - Validaciones de negocio y precios
 * - Gestion de disponibilidad de platos
 * - Busquedas por tipo, precio e ingredientes
 * - Validaciones de unicidad de nombre
 * - Paginacion para consultas grandes
 * - Transacciones para integridad de datos
 * - Logging para auditoria
 * 
 * Uso: Se utiliza en controladores para operaciones de gestion del menu
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DishService {
    
    // Repositorio para operaciones de base de datos de platos
    private final DishRepository dishRepository;
    
    // ==================== METODOS DE CREACION ====================
    
    /**
     * Crea un nuevo plato en el menu
     * 
     * Este metodo es CRITICO para la gestion del menu ya que valida la
     * unicidad del nombre del plato y asegura precios validos.
     * 
     * @param request DTO con los datos del plato a crear
     * @return DishResponse con los datos del plato creado
     * @throws IllegalArgumentException si el nombre del plato ya existe
     */
    @Transactional
    public DishResponse createDish(CreateDishRequest request) {
        log.info("Creando nuevo plato: {}", request.getName());
        
        // Validar unicidad del nombre del plato
        if (dishRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("El nombre del plato ya existe: " + request.getName());
        }
        
        // Crear entidad plato
        Dish dish = Dish.builder()
                .name(request.getName())
                .type(request.getType())
                .price(request.getPrice())
                .description(request.getDescription())
                .preparationTimeMinutes(request.getPreparationTimeMinutes())
                .ingredients(request.getIngredients())
                .allergens(request.getAllergens())
                .calories(request.getCalories())
                .isAvailable(request.getIsAvailable())
                .build();
        
        // Guardar plato
        Dish savedDish = dishRepository.save(dish);
        log.info("Plato creado exitosamente con ID: {}", savedDish.getId());
        
        return mapToDishResponse(savedDish);
    }
    
    // ==================== METODOS DE CONSULTA ====================
    
    /**
     * Obtiene un plato por su ID
     * 
     * @param id ID del plato a buscar
     * @return DishResponse con los datos del plato
     * @throws IllegalArgumentException si el plato no existe
     */
    public DishResponse getDishById(Long id) {
        log.debug("Buscando plato por ID: {}", id);
        
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado con ID: " + id));
        
        return mapToDishResponse(dish);
    }
    
    /**
     * Obtiene un plato por su nombre
     * 
     * @param name Nombre del plato a buscar
     * @return DishResponse con los datos del plato
     * @throws IllegalArgumentException si el plato no existe
     */
    public DishResponse getDishByName(String name) {
        log.debug("Buscando plato por nombre: {}", name);
        
        Dish dish = dishRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado con nombre: " + name));
        
        return mapToDishResponse(dish);
    }
    
    /**
     * Obtiene todos los platos con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Page con platos paginados
     */
    public Page<DishResponse> getAllDishes(Pageable pageable) {
        log.debug("Obteniendo todos los platos con paginacion: {}", pageable);
        
        Page<Dish> dishes = dishRepository.findAll(pageable);
        return dishes.map(this::mapToDishResponse);
    }
    
    /**
     * Obtiene platos disponibles
     * 
     * @return Lista de platos disponibles
     */
    public List<DishResponse> getAvailableDishes() {
        log.debug("Obteniendo platos disponibles");
        
        List<Dish> dishes = dishRepository.findAvailableDishes();
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Obtiene platos por tipo
     * 
     * @param type Tipo de plato a buscar
     * @return Lista de platos del tipo especificado
     */
    public List<DishResponse> getDishesByType(DishType type) {
        log.debug("Obteniendo platos por tipo: {}", type);
        
        List<Dish> dishes = dishRepository.findByTypeAndIsAvailable(type, true);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Obtiene platos por rango de precio
     * 
     * @param minPrice Precio minimo
     * @param maxPrice Precio maximo
     * @return Lista de platos en el rango de precio especificado
     */
    public List<DishResponse> getDishesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.debug("Obteniendo platos por rango de precio: {} - {}", minPrice, maxPrice);
        
        List<Dish> dishes = dishRepository.findDishesByPriceRange(minPrice, maxPrice);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Obtiene platos por tiempo de preparacion maximo
     * 
     * @param maxTime Tiempo maximo de preparacion en minutos
     * @return Lista de platos con tiempo de preparacion menor o igual al especificado
     */
    public List<DishResponse> getDishesByMaxPreparationTime(Integer maxTime) {
        log.debug("Obteniendo platos por tiempo maximo de preparacion: {} minutos", maxTime);
        
        List<Dish> dishes = dishRepository.findDishesByMaxPreparationTime(maxTime);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Busca platos por nombre (busqueda parcial)
     * 
     * @param name Nombre o parte del nombre a buscar
     * @return Lista de platos que coinciden con la busqueda
     */
    public List<DishResponse> searchDishesByName(String name) {
        log.debug("Buscando platos por nombre: {}", name);
        
        List<Dish> dishes = dishRepository.findDishesByNameContaining(name);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Busca platos por ingrediente
     * 
     * @param ingredient Ingrediente a buscar
     * @return Lista de platos que contienen el ingrediente especificado
     */
    public List<DishResponse> searchDishesByIngredient(String ingredient) {
        log.debug("Buscando platos por ingrediente: {}", ingredient);
        
        List<Dish> dishes = dishRepository.findDishesByIngredient(ingredient);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Busca platos por alergeno
     * 
     * @param allergen Alergeno a buscar
     * @return Lista de platos que contienen el alergeno especificado
     */
    public List<DishResponse> searchDishesByAllergen(String allergen) {
        log.debug("Buscando platos por alergeno: {}", allergen);
        
        List<Dish> dishes = dishRepository.findDishesByAllergen(allergen);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Busca platos sin alergeno especifico
     * 
     * @param allergen Alergeno a excluir
     * @return Lista de platos que no contienen el alergeno especificado
     */
    public List<DishResponse> searchDishesWithoutAllergen(String allergen) {
        log.debug("Buscando platos sin alergeno: {}", allergen);
        
        List<Dish> dishes = dishRepository.findDishesWithoutAllergen(allergen);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    /**
     * Obtiene platos mas populares
     * 
     * @param pageable Configuracion de paginacion
     * @return Lista de platos mas populares
     */
    public List<DishResponse> getMostPopularDishes(Pageable pageable) {
        log.debug("Obteniendo platos mas populares");
        
        List<Dish> dishes = dishRepository.findMostPopularDishes(pageable);
        return dishes.stream()
                .map(this::mapToDishResponse)
                .toList();
    }
    
    // ==================== METODOS DE ACTUALIZACION ====================
    
    /**
     * Actualiza un plato existente
     * 
     * Este metodo es CRITICO para la gestion del menu ya que valida la
     * unicidad del nombre del plato y asegura precios validos.
     * 
     * @param id ID del plato a actualizar
     * @param request DTO con los datos a actualizar
     * @return DishResponse con los datos del plato actualizado
     * @throws IllegalArgumentException si el plato no existe o hay conflictos de unicidad
     */
    @Transactional
    public DishResponse updateDish(Long id, UpdateDishRequest request) {
        log.info("Actualizando plato con ID: {}", id);
        
        // Buscar plato existente
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado con ID: " + id));
        
        // Validar unicidad del nombre del plato si se proporciona
        if (request.getName() != null && !request.getName().equals(dish.getName())) {
            if (dishRepository.existsByName(request.getName())) {
                throw new IllegalArgumentException("El nombre del plato ya existe: " + request.getName());
            }
            dish.setName(request.getName());
        }
        
        // Actualizar campos opcionales
        if (request.getType() != null) {
            dish.setType(request.getType());
        }
        
        if (request.getPrice() != null) {
            dish.setPrice(request.getPrice());
        }
        
        if (request.getDescription() != null) {
            dish.setDescription(request.getDescription());
        }
        
        if (request.getPreparationTimeMinutes() != null) {
            dish.setPreparationTimeMinutes(request.getPreparationTimeMinutes());
        }
        
        if (request.getIngredients() != null) {
            dish.setIngredients(request.getIngredients());
        }
        
        if (request.getAllergens() != null) {
            dish.setAllergens(request.getAllergens());
        }
        
        if (request.getCalories() != null) {
            dish.setCalories(request.getCalories());
        }
        
        if (request.getIsAvailable() != null) {
            dish.setIsAvailable(request.getIsAvailable());
        }
        
        // Guardar cambios
        Dish updatedDish = dishRepository.save(dish);
        log.info("Plato actualizado exitosamente con ID: {}", updatedDish.getId());
        
        return mapToDishResponse(updatedDish);
    }
    
    // ==================== METODOS DE GESTION DE DISPONIBILIDAD ====================
    
    /**
     * Activa un plato en el menu
     * 
     * @param id ID del plato a activar
     * @return DishResponse con los datos del plato actualizado
     * @throws IllegalArgumentException si el plato no existe
     */
    @Transactional
    public DishResponse activateDish(Long id) {
        log.info("Activando plato con ID: {}", id);
        
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado con ID: " + id));
        
        dish.setIsAvailable(true);
        Dish updatedDish = dishRepository.save(dish);
        
        log.info("Plato activado exitosamente con ID: {}", id);
        return mapToDishResponse(updatedDish);
    }
    
    /**
     * Desactiva un plato del menu
     * 
     * @param id ID del plato a desactivar
     * @return DishResponse con los datos del plato actualizado
     * @throws IllegalArgumentException si el plato no existe
     */
    @Transactional
    public DishResponse deactivateDish(Long id) {
        log.info("Desactivando plato con ID: {}", id);
        
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado con ID: " + id));
        
        dish.setIsAvailable(false);
        Dish updatedDish = dishRepository.save(dish);
        
        log.info("Plato desactivado exitosamente con ID: {}", id);
        return mapToDishResponse(updatedDish);
    }
    
    /**
     * Actualiza el precio de un plato
     * 
     * @param id ID del plato
     * @param newPrice Nuevo precio del plato
     * @return DishResponse con los datos del plato actualizado
     * @throws IllegalArgumentException si el plato no existe o el precio no es valido
     */
    @Transactional
    public DishResponse updateDishPrice(Long id, BigDecimal newPrice) {
        log.info("Actualizando precio del plato con ID: {} a {}", id, newPrice);
        
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plato no encontrado con ID: " + id));
        
        if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        
        dish.setPrice(newPrice);
        Dish updatedDish = dishRepository.save(dish);
        
        log.info("Precio del plato actualizado exitosamente con ID: {}", id);
        return mapToDishResponse(updatedDish);
    }
    
    // ==================== METODOS DE VALIDACION ====================
    
    /**
     * Verifica si un nombre de plato esta disponible
     * 
     * @param name Nombre del plato a verificar
     * @param dishId ID del plato actual (opcional para creacion)
     * @return true si el nombre esta disponible, false en caso contrario
     */
    public boolean isDishNameAvailable(String name, Long dishId) {
        return dishRepository.isDishNameAvailable(name, dishId);
    }
    
    /**
     * Verifica si un plato puede ser eliminado
     * 
     * @param dishId ID del plato
     * @return true si el plato puede ser eliminado, false en caso contrario
     */
    public boolean canDishBeDeleted(Long dishId) {
        return dishRepository.canDishBeDeleted(dishId);
    }
    
    /**
     * Verifica si un plato esta siendo usado en pedidos activos
     * 
     * @param dishId ID del plato
     * @return true si el plato esta en pedidos activos, false en caso contrario
     */
    public boolean isDishInActiveOrders(Long dishId) {
        return dishRepository.isDishInActiveOrders(dishId);
    }
    
    // ==================== METODOS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de platos por tipo
     * 
     * @return Lista de estadisticas por tipo
     */
    public List<Object[]> getDishStatisticsByType() {
        log.debug("Obteniendo estadisticas de platos por tipo");
        return dishRepository.getDishStatisticsByType();
    }
    
    /**
     * Obtiene estadisticas de platos por rango de precio
     * 
     * @return Lista de estadisticas por rango de precio
     */
    public List<Object[]> getDishStatisticsByPriceRange() {
        log.debug("Obteniendo estadisticas de platos por rango de precio");
        return dishRepository.getDishStatisticsByPriceRange();
    }
    
    /**
     * Cuenta platos disponibles por tipo
     * 
     * @param type Tipo de plato
     * @return Cantidad de platos disponibles del tipo especificado
     */
    public long countAvailableDishesByType(DishType type) {
        return dishRepository.countAvailableDishesByType(type);
    }
    
    /**
     * Obtiene el precio promedio por tipo de plato
     * 
     * @return Lista de precios promedio por tipo
     */
    public List<Object[]> getAveragePriceByType() {
        log.debug("Obteniendo precio promedio por tipo de plato");
        return dishRepository.getAveragePriceByType();
    }
    
    // ==================== METODOS PRIVADOS ====================
    
    /**
     * Mapea una entidad Dish a DishResponse
     * 
     * @param dish Entidad Dish a mapear
     * @return DishResponse mapeado
     */
    private DishResponse mapToDishResponse(Dish dish) {
        return DishResponse.builder()
                .id(dish.getId())
                .name(dish.getName())
                .type(dish.getType())
                .price(dish.getPrice())
                .description(dish.getDescription())
                .isAvailable(dish.getIsAvailable())
                .preparationTimeMinutes(dish.getPreparationTimeMinutes())
                .ingredients(dish.getIngredients())
                .allergens(dish.getAllergens())
                .calories(dish.getCalories())
                .createdAt(dish.getCreatedAt())
                .updatedAt(dish.getUpdatedAt())
                .build();
    }
}
