package com.example.demo.restaurant.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para respuestas paginadas
 * 
 * Esta clase es CRITICA para el rendimiento de la API ya que proporciona
 * paginacion consistente en toda la aplicacion. Mejora significativamente
 * el performance en consultas grandes y facilita la navegacion de datos.
 * 
 * Caracteristicas principales:
 * - Paginacion estandarizada para todas las consultas
 * - Informacion completa de navegacion (primera, ultima, siguiente, anterior)
 * - Metadatos de paginacion (total de elementos, paginas, etc.)
 * - Conversion automatica desde Page de Spring Data
 * - Soporte para listas vacias
 * - Metodos estaticos para crear respuestas comunes
 * 
 * @param <T> Tipo de elementos contenidos en la pagina
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    
    // Lista de elementos de la pagina actual
    private List<T> content;
    
    // Numero de pagina actual (basado en 0)
    private int page;
    
    // Tamaño de la pagina (cantidad de elementos por pagina)
    private int size;
    
    // Total de elementos en todas las paginas
    private long totalElements;
    
    // Total de paginas disponibles
    private int totalPages;
    
    // Indica si es la primera pagina
    private boolean first;
    
    // Indica si es la ultima pagina
    private boolean last;
    
    // Indica si hay una pagina siguiente
    private boolean hasNext;
    
    // Indica si hay una pagina anterior
    private boolean hasPrevious;
    
    // ==================== METODOS ESTATICOS ====================
    
    /**
     * Crea una respuesta paginada desde Page de Spring Data
     * Convierte automaticamente la Page de Spring en nuestro DTO
     * 
     * @param page Page de Spring Data a convertir
     * @return PageResponse con los datos de la Page
     */
    public static <T> PageResponse<T> of(org.springframework.data.domain.Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
    
    /**
     * Crea una respuesta paginada vacia
     * Util para casos donde no hay resultados o errores
     * 
     * @return PageResponse vacia con valores por defecto
     */
    public static <T> PageResponse<T> empty() {
        return PageResponse.<T>builder()
                .content(List.of())
                .page(0)
                .size(0)
                .totalElements(0)
                .totalPages(0)
                .first(true)
                .last(true)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }
}
