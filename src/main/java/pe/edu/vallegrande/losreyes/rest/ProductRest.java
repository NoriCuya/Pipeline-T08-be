package pe.edu.vallegrande.losreyes.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.losreyes.model.Product;
import pe.edu.vallegrande.losreyes.model.ProductRequest;
import pe.edu.vallegrande.losreyes.service.ProductService;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Product management")
public class ProductRest {

    private final ProductService service;

    @Operation(summary = "List active products")
    @GetMapping
    public Mono<ResponseEntity<List<Product>>> getAllActive() {
        return service.findAllActive()
                .collectList() // 👈 Convierte el flujo reactivo en una lista cerrada JSON
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Search products by status, name or minimum stock")
    @GetMapping("/search")
    public Mono<ResponseEntity<List<Product>>> search(@RequestParam(required = false) Boolean status,
                                                      @RequestParam(required = false) String name,
                                                      @RequestParam(required = false) Integer minStock) {
        return service.search(status, name, minStock)
                .collectList() // 👈 Evita el error ERR_INCOMPLETE_CHUNKED_ENCODING
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "List all products")
    @GetMapping("/all")
    public Mono<ResponseEntity<List<Product>>> getAll() {
        return service.findAll()
                .collectList() // 👈 Cierra el flujo de datos para que llegue limpio a React Native
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "List inactive products")
    @GetMapping("/inactive")
    public Mono<ResponseEntity<List<Product>>> getAllInactive() {
        return service.findAllInactive()
                .collectList()
                .map(ResponseEntity::ok);
    }

    @Operation(summary = "Find product by ID")
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Product>> getById(@PathVariable String id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create product")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> create(
            @RequestBody(
                    description = "Datos ingresables para registrar un producto. El id, estado y auditoria los genera el backend.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ProductRequest.class))
            )
            @org.springframework.web.bind.annotation.RequestBody ProductRequest product) {
        return service.create(toProduct(product));
    }

    @Operation(summary = "Update product")
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Product>> update(@PathVariable String id,
                                                @RequestBody(
                                                        description = "Datos ingresables para actualizar un producto. Conserva id y auditoria original.",
                                                        required = true,
                                                        content = @Content(schema = @Schema(implementation = ProductRequest.class))
                                                )
                                                @org.springframework.web.bind.annotation.RequestBody ProductRequest product) {
        return service.update(id, toProduct(product))
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete product")
    @PatchMapping("/delete/{id}")
    public Mono<ResponseEntity<Product>> delete(@PathVariable String id) {
        return service.deleteLogical(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Restore product")
    @PatchMapping("/restore/{id}")
    public Mono<ResponseEntity<Product>> restore(@PathVariable String id) {
        return service.restore(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    private Product toProduct(ProductRequest request) {
        Product product = new Product();
        product.setProductName(request.getProductName());
        product.setSku(request.getSku());
        product.setBrand(request.getBrand());
        product.setAttributes(request.getAttributes());
        product.setCategoryId(request.getCategoryId());
        product.setUnitPrice(request.getUnitPrice());
        product.setStock(request.getStock());
        product.setAlcoholPercentage(request.getAlcoholPercentage());
        product.setExpirationDate(request.getExpirationDate());
        product.setLimitedEdition(request.getLimitedEdition());
        return product;
    }
}