package pe.edu.vallegrande.losreyes.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.vallegrande.losreyes.model.Product;
import pe.edu.vallegrande.losreyes.repository.ProductRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final ZoneId ZONE_PERU = ZoneId.of("America/Lima");
    private final ProductRepository repository;

    // 🔴 Parche de seguridad en memoria para registros antiguos o incompletos
    private Product parcharProductoAntiguo(Product product) {
        if (product == null) return null;
        
        // Si el registro antiguo en Mongo no tenía el campo status, le ponemos true por defecto en memoria
        if (product.getStatus() == null) {
            product.setStatus(true); 
        }
        // Evitamos nulos en nombres o SKU para que el frontend no rompa al hacer filtros por texto
        if (product.getProductName() == null) product.setProductName("Producto sin Nombre");
        if (product.getSku() == null) product.setSku("SIN-SKU");
        
        return product;
    }

    public Flux<Product> findAll() {
        return repository.findAll()
                .onErrorResume(e -> Flux.empty()) // 👈 Si un registro está totalmente roto, lo ignora y no tumba la app
                .map(this::parcharProductoAntiguo)
                .filter(p -> p != null);
    }

    public Flux<Product> findAllActive() {
        // Combinamos la búsqueda por si en la base de datos es nulo o true
        return repository.findAll()
                .onErrorResume(e -> Flux.empty())
                .map(this::parcharProductoAntiguo)
                .filter(p -> p != null && Boolean.TRUE.equals(p.getStatus()));
    }

    public Flux<Product> findAllInactive() {
        return repository.findAll()
                .onErrorResume(e -> Flux.empty())
                .map(this::parcharProductoAntiguo)
                .filter(p -> p != null && Boolean.FALSE.equals(p.getStatus()));
    }

    public Flux<Product> search(Boolean status, String name, Integer minStock) {
        // Usamos el flujo general parchado para aplicar los filtros de forma segura sin caídas 500
        return repository.findAll()
                .onErrorResume(e -> Flux.empty())
                .map(this::parcharProductoAntiguo)
                .filter(product -> {
                    if (product == null) return false;

                    // Filtro de Estado
                    if (status != null && !status.equals(product.getStatus())) return false;

                    // Filtro de Nombre
                    if (name != null && !name.isBlank()) {
                        if (!product.getProductName().toLowerCase().contains(name.toLowerCase())) return false;
                    }

                    // Filtro de Stock Mínimo
                    if (minStock != null) {
                        if (product.getStock() == null || product.getStock() < minStock) return false;
                    }

                    return true;
                });
    }

    public Mono<Product> findById(String id) {
        return repository.findById(id)
                .map(this::parcharProductoAntiguo);
    }

    public Mono<Product> create(Product product) {
        product.setId(null);
        product.setStatus(true);
        product.setCreatedAt(now());
        product.setUpdatedAt(null);
        product.setDeletedAt(null);
        product.setRestoredAt(null);
        return repository.save(product);
    }

    public Mono<Product> update(String id, Product product) {
        return repository.findById(id)
                .flatMap(existing -> {
                    product.setId(id);
                    product.setCreatedAt(existing.getCreatedAt());
                    product.setDeletedAt(existing.getDeletedAt());
                    product.setRestoredAt(existing.getRestoredAt());
                    product.setUpdatedAt(now());

                    if (product.getStatus() == null) {
                        product.setStatus(existing.getStatus() != null ? existing.getStatus() : true);
                    }

                    return repository.save(product);
                });
    }

    public Mono<Product> deleteLogical(String id) {
        return repository.findById(id)
                .flatMap(product -> {
                    LocalDateTime timestamp = now();
                    product.setStatus(false);
                    product.setUpdatedAt(timestamp);
                    product.setDeletedAt(timestamp);
                    return repository.save(product);
                });
    }

    public Mono<Product> restore(String id) {
        return repository.findById(id)
                .flatMap(product -> {
                    LocalDateTime timestamp = now();
                    product.setStatus(true);
                    product.setUpdatedAt(timestamp);
                    product.setRestoredAt(timestamp);
                    return repository.save(product);
                });
    }

    private LocalDateTime now() {
        return LocalDateTime.now(ZONE_PERU);
    }
}