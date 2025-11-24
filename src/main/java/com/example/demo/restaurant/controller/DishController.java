package com.example.demo.restaurant.controller;

import com.example.demo.restaurant.dto.common.ApiResponse;
import com.example.demo.restaurant.dto.common.PageResponse;
import com.example.demo.restaurant.dto.request.CreateDishRequest;
import com.example.demo.restaurant.dto.request.UpdateDishRequest;
import com.example.demo.restaurant.dto.response.DishResponse;
import com.example.demo.restaurant.enums.DishType;
import com.example.demo.restaurant.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controlador REST para la gestion de platos
 * 
 * Este controlador es CRITICO para la gestion del menu del restaurante ya que
 * expone endpoints REST para operaciones de platos con documentacion OpenAPI
 * completa. Proporciona endpoints seguros y validados para el frontend.
 * 
 * Caracteristicas principales:
 * - Endpoints REST completos para CRUD de platos
 * - Documentacion OpenAPI con Swagger
 * - Validaciones de entrada con Bean Validation
 * - Respuestas estandarizadas con ApiResponse
 * - Paginacion para consultas grandes
 * - Manejo de errores consistente
 * - Logging para auditoria
 * - Gestion de disponibilidad de platos
 * 
 * Uso: Se utiliza por el frontend para operaciones de gestion del menu
 */
@RestController
@RequestMapping("/api/dishes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Platos", description = "API para la gestion del menu del restaurante")
public class DishController {
    
    // Servicio para operaciones de negocio de platos
    private final DishService dishService;
    
    // ==================== ENDPOINTS DE CREACION ====================
    
    /**
     * Crea un nuevo plato en el menu
     * 
     * @param request DTO con los datos del plato a crear
     * @return Respuesta con el plato creado
     */
    @PostMapping
    @Operation(summary = "Crear plato", description = "Crea un nuevo plato en el menu")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Plato creado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: nombre del plato ya existe")
    })
    public ResponseEntity<ApiResponse<DishResponse>> createDish(
            @Valid @RequestBody CreateDishRequest request) {
        
        log.info("Creando plato: {}", request.getName());
        
        try {
            DishResponse dish = dishService.createDish(request);
            ApiResponse<DishResponse> response = ApiResponse.success("Plato creado exitosamente", dish);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al crear plato: {}", e.getMessage());
            ApiResponse<DishResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE CONSULTA ====================
    
    /**
     * Obtiene un plato por su ID
     * 
     * @param id ID del plato
     * @return Respuesta con el plato encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener plato por ID", description = "Obtiene un plato especifico por su ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plato encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plato no encontrado")
    })
    public ResponseEntity<ApiResponse<DishResponse>> getDishById(
            @Parameter(description = "ID del plato") @PathVariable Long id) {
        
        log.debug("Obteniendo plato con ID: {}", id);
        
        try {
            DishResponse dish = dishService.getDishById(id);
            ApiResponse<DishResponse> response = ApiResponse.success(dish);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener plato: {}", e.getMessage());
            ApiResponse<DishResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene un plato por su nombre
     * 
     * @param name Nombre del plato
     * @return Respuesta con el plato encontrado
     */
    @GetMapping("/name/{name}")
    @Operation(summary = "Obtener plato por nombre", description = "Obtiene un plato especifico por su nombre")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plato encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plato no encontrado")
    })
    public ResponseEntity<ApiResponse<DishResponse>> getDishByName(
            @Parameter(description = "Nombre del plato") @PathVariable String name) {
        
        log.debug("Obteniendo plato con nombre: {}", name);
        
        try {
            DishResponse dish = dishService.getDishByName(name);
            ApiResponse<DishResponse> response = ApiResponse.success(dish);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al obtener plato: {}", e.getMessage());
            ApiResponse<DishResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Obtiene todos los platos con paginacion
     * 
     * @param pageable Configuracion de paginacion
     * @return Respuesta con platos paginados
     */
    @GetMapping
    @Operation(summary = "Obtener todos los platos", description = "Obtiene todos los platos con paginacion")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Platos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<PageResponse<DishResponse>>> getAllDishes(
            @Parameter(description = "Configuracion de paginacion") Pageable pageable) {
        
        log.debug("Obteniendo todos los platos con paginacion: {}", pageable);
        
        Page<DishResponse> dishes = dishService.getAllDishes(pageable);
        PageResponse<DishResponse> pageResponse = PageResponse.of(dishes);
        ApiResponse<PageResponse<DishResponse>> response = ApiResponse.success(pageResponse);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene platos disponibles
     * 
     * @return Respuesta con platos disponibles
     */
    @GetMapping("/available")
    @Operation(summary = "Obtener platos disponibles", description = "Obtiene todos los platos disponibles")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Platos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> getAvailableDishes() {
        
        log.debug("Obteniendo platos disponibles");
        
        List<DishResponse> dishes = dishService.getAvailableDishes();
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene platos por tipo
     * 
     * @param type Tipo de plato
     * @return Respuesta con platos del tipo especificado
     */
    @GetMapping("/type/{type}")
    @Operation(summary = "Obtener platos por tipo", description = "Obtiene todos los platos de un tipo especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Platos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> getDishesByType(
            @Parameter(description = "Tipo de plato") @PathVariable DishType type) {
        
        log.debug("Obteniendo platos por tipo: {}", type);
        
        List<DishResponse> dishes = dishService.getDishesByType(type);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene platos por rango de precio
     * 
     * @param minPrice Precio minimo
     * @param maxPrice Precio maximo
     * @return Respuesta con platos en el rango de precio especificado
     */
    @GetMapping("/price-range")
    @Operation(summary = "Obtener platos por rango de precio", description = "Obtiene platos en un rango de precio especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Platos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> getDishesByPriceRange(
            @Parameter(description = "Precio minimo") @RequestParam BigDecimal minPrice,
            @Parameter(description = "Precio maximo") @RequestParam BigDecimal maxPrice) {
        
        log.debug("Obteniendo platos por rango de precio: {} - {}", minPrice, maxPrice);
        
        List<DishResponse> dishes = dishService.getDishesByPriceRange(minPrice, maxPrice);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene platos por tiempo de preparacion maximo
     * 
     * @param maxTime Tiempo maximo de preparacion en minutos
     * @return Respuesta con platos con tiempo de preparacion menor o igual al especificado
     */
    @GetMapping("/preparation-time/{maxTime}")
    @Operation(summary = "Obtener platos por tiempo de preparacion", description = "Obtiene platos con tiempo de preparacion maximo")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Platos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> getDishesByMaxPreparationTime(
            @Parameter(description = "Tiempo maximo de preparacion en minutos") @PathVariable Integer maxTime) {
        
        log.debug("Obteniendo platos por tiempo maximo de preparacion: {} minutos", maxTime);
        
        List<DishResponse> dishes = dishService.getDishesByMaxPreparationTime(maxTime);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca platos por nombre
     * 
     * @param name Nombre o parte del nombre a buscar
     * @return Respuesta con platos que coinciden con la busqueda
     */
    @GetMapping("/search/name")
    @Operation(summary = "Buscar platos por nombre", description = "Busca platos por nombre o parte del nombre")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Busqueda completada")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> searchDishesByName(
            @Parameter(description = "Nombre o parte del nombre a buscar") @RequestParam String name) {
        
        log.debug("Buscando platos por nombre: {}", name);
        
        List<DishResponse> dishes = dishService.searchDishesByName(name);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca platos por ingrediente
     * 
     * @param ingredient Ingrediente a buscar
     * @return Respuesta con platos que contienen el ingrediente especificado
     */
    @GetMapping("/search/ingredient")
    @Operation(summary = "Buscar platos por ingrediente", description = "Busca platos que contienen un ingrediente especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Busqueda completada")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> searchDishesByIngredient(
            @Parameter(description = "Ingrediente a buscar") @RequestParam String ingredient) {
        
        log.debug("Buscando platos por ingrediente: {}", ingredient);
        
        List<DishResponse> dishes = dishService.searchDishesByIngredient(ingredient);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca platos por alergeno
     * 
     * @param allergen Alergeno a buscar
     * @return Respuesta con platos que contienen el alergeno especificado
     */
    @GetMapping("/search/allergen")
    @Operation(summary = "Buscar platos por alergeno", description = "Busca platos que contienen un alergeno especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Busqueda completada")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> searchDishesByAllergen(
            @Parameter(description = "Alergeno a buscar") @RequestParam String allergen) {
        
        log.debug("Buscando platos por alergeno: {}", allergen);
        
        List<DishResponse> dishes = dishService.searchDishesByAllergen(allergen);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Busca platos sin alergeno especifico
     * 
     * @param allergen Alergeno a excluir
     * @return Respuesta con platos que no contienen el alergeno especificado
     */
    @GetMapping("/search/without-allergen")
    @Operation(summary = "Buscar platos sin alergeno", description = "Busca platos que no contienen un alergeno especifico")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Busqueda completada")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> searchDishesWithoutAllergen(
            @Parameter(description = "Alergeno a excluir") @RequestParam String allergen) {
        
        log.debug("Buscando platos sin alergeno: {}", allergen);
        
        List<DishResponse> dishes = dishService.searchDishesWithoutAllergen(allergen);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene platos mas populares
     * 
     * @param pageable Configuracion de paginacion
     * @return Respuesta con platos mas populares
     */
    @GetMapping("/popular")
    @Operation(summary = "Obtener platos mas populares", description = "Obtiene los platos mas populares del menu")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Platos obtenidos exitosamente")
    })
    public ResponseEntity<ApiResponse<List<DishResponse>>> getMostPopularDishes(
            @Parameter(description = "Configuracion de paginacion") Pageable pageable) {
        
        log.debug("Obteniendo platos mas populares");
        
        List<DishResponse> dishes = dishService.getMostPopularDishes(pageable);
        ApiResponse<List<DishResponse>> response = ApiResponse.success(dishes);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ACTUALIZACION ====================
    
    /**
     * Actualiza un plato existente
     * 
     * @param id ID del plato a actualizar
     * @param request DTO con los datos a actualizar
     * @return Respuesta con el plato actualizado
     */
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar plato", description = "Actualiza un plato existente")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plato actualizado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada invalidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plato no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto: nombre del plato ya existe")
    })
    public ResponseEntity<ApiResponse<DishResponse>> updateDish(
            @Parameter(description = "ID del plato") @PathVariable Long id,
            @Valid @RequestBody UpdateDishRequest request) {
        
        log.info("Actualizando plato con ID: {}", id);
        
        try {
            DishResponse dish = dishService.updateDish(id, request);
            ApiResponse<DishResponse> response = ApiResponse.success("Plato actualizado exitosamente", dish);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al actualizar plato: {}", e.getMessage());
            ApiResponse<DishResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE GESTION DE DISPONIBILIDAD ====================
    
    /**
     * Activa un plato en el menu
     * 
     * @param id ID del plato a activar
     * @return Respuesta con el plato actualizado
     */
    @PutMapping("/{id}/activate")
    @Operation(summary = "Activar plato", description = "Activa un plato en el menu")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plato activado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plato no encontrado")
    })
    public ResponseEntity<ApiResponse<DishResponse>> activateDish(
            @Parameter(description = "ID del plato") @PathVariable Long id) {
        
        log.info("Activando plato con ID: {}", id);
        
        try {
            DishResponse dish = dishService.activateDish(id);
            ApiResponse<DishResponse> response = ApiResponse.success("Plato activado exitosamente", dish);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al activar plato: {}", e.getMessage());
            ApiResponse<DishResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Desactiva un plato del menu
     * 
     * @param id ID del plato a desactivar
     * @return Respuesta con el plato actualizado
     */
    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Desactivar plato", description = "Desactiva un plato del menu")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Plato desactivado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plato no encontrado")
    })
    public ResponseEntity<ApiResponse<DishResponse>> deactivateDish(
            @Parameter(description = "ID del plato") @PathVariable Long id) {
        
        log.info("Desactivando plato con ID: {}", id);
        
        try {
            DishResponse dish = dishService.deactivateDish(id);
            ApiResponse<DishResponse> response = ApiResponse.success("Plato desactivado exitosamente", dish);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al desactivar plato: {}", e.getMessage());
            ApiResponse<DishResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Actualiza el precio de un plato
     * 
     * @param id ID del plato
     * @param newPrice Nuevo precio del plato
     * @return Respuesta con el plato actualizado
     */
    @PutMapping("/{id}/price")
    @Operation(summary = "Actualizar precio", description = "Actualiza el precio de un plato")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Precio actualizado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Precio invalido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Plato no encontrado")
    })
    public ResponseEntity<ApiResponse<DishResponse>> updateDishPrice(
            @Parameter(description = "ID del plato") @PathVariable Long id,
            @Parameter(description = "Nuevo precio del plato") @RequestParam BigDecimal newPrice) {
        
        log.info("Actualizando precio del plato con ID: {} a {}", id, newPrice);
        
        try {
            DishResponse dish = dishService.updateDishPrice(id, newPrice);
            ApiResponse<DishResponse> response = ApiResponse.success("Precio actualizado exitosamente", dish);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error al actualizar precio: {}", e.getMessage());
            ApiResponse<DishResponse> response = ApiResponse.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    // ==================== ENDPOINTS DE VALIDACION ====================
    
    /**
     * Verifica si un nombre de plato esta disponible
     * 
     * @param name Nombre del plato a verificar
     * @param dishId ID del plato actual (opcional)
     * @return Respuesta con el resultado de la validacion
     */
    @GetMapping("/validate/name")
    @Operation(summary = "Validar nombre de plato", description = "Verifica si un nombre de plato esta disponible")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Validacion completada")
    })
    public ResponseEntity<ApiResponse<Boolean>> validateDishName(
            @Parameter(description = "Nombre del plato a verificar") @RequestParam String name,
            @Parameter(description = "ID del plato actual (opcional)") @RequestParam(required = false) Long dishId) {
        
        log.debug("Validando nombre de plato: {} para plato: {}", name, dishId);
        
        boolean isAvailable = dishService.isDishNameAvailable(name, dishId);
        ApiResponse<Boolean> response = ApiResponse.success(isAvailable);
        
        return ResponseEntity.ok(response);
    }
    
    // ==================== ENDPOINTS DE ESTADISTICAS ====================
    
    /**
     * Obtiene estadisticas de platos por tipo
     * 
     * @return Respuesta con estadisticas por tipo
     */
    @GetMapping("/statistics/type")
    @Operation(summary = "Estadisticas por tipo", description = "Obtiene estadisticas de platos por tipo")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getDishStatisticsByType() {
        
        log.debug("Obteniendo estadisticas de platos por tipo");
        
        List<Object[]> statistics = dishService.getDishStatisticsByType();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene estadisticas de platos por rango de precio
     * 
     * @return Respuesta con estadisticas por rango de precio
     */
    @GetMapping("/statistics/price-range")
    @Operation(summary = "Estadisticas por rango de precio", description = "Obtiene estadisticas de platos por rango de precio")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getDishStatisticsByPriceRange() {
        
        log.debug("Obteniendo estadisticas de platos por rango de precio");
        
        List<Object[]> statistics = dishService.getDishStatisticsByPriceRange();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene el precio promedio por tipo de plato
     * 
     * @return Respuesta con precios promedio por tipo
     */
    @GetMapping("/statistics/average-price-by-type")
    @Operation(summary = "Precio promedio por tipo", description = "Obtiene el precio promedio por tipo de plato")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Estadisticas obtenidas exitosamente")
    })
    public ResponseEntity<ApiResponse<List<Object[]>>> getAveragePriceByType() {
        
        log.debug("Obteniendo precio promedio por tipo de plato");
        
        List<Object[]> statistics = dishService.getAveragePriceByType();
        ApiResponse<List<Object[]>> response = ApiResponse.success(statistics);
        
        return ResponseEntity.ok(response);
    }
}
