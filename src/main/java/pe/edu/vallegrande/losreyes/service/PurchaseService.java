package pe.edu.vallegrande.losreyes.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.vallegrande.losreyes.model.Product;
import pe.edu.vallegrande.losreyes.model.Purchase;
import pe.edu.vallegrande.losreyes.model.PurchaseDetail;
import pe.edu.vallegrande.losreyes.repository.ProductRepository;
import pe.edu.vallegrande.losreyes.repository.PurchaseRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");

    private final PurchaseRepository repository;
    private final ProductRepository productRepository;

    public Flux<Purchase> findAll() {
        return repository.findAll();
    }

    public Mono<Purchase> findById(String id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(notFound("Compra no encontrada")));
    }

    public Mono<Purchase> create(Purchase purchase) {
        purchase.setId(null);

        ResponseStatusException validationError = validateHeader(purchase);
        if (validationError != null) {
            return Mono.error(validationError);
        }

        return completeDetails(purchase.getDetalles())
                .flatMap(detalles -> {
                    purchase.setDetalles(detalles);
                    purchase.setTotal(calculateTotal(detalles));
                    purchase.setStatus(true);
                    purchase.setCreatedAt(LocalDateTime.now(ZONA_PERU));
                    purchase.setUpdatedAt(null);
                    purchase.setDeletedAt(null);
                    purchase.setRestoredAt(null);
                    return repository.save(purchase);
                });
    }

    public Mono<Purchase> update(String id, Purchase purchase) {
        ResponseStatusException validationError = validateHeader(purchase);
        if (validationError != null) {
            return Mono.error(validationError);
        }

        return repository.findById(id)
                .switchIfEmpty(Mono.error(notFound("Compra no encontrada")))
                .flatMap(existing -> completeDetails(purchase.getDetalles())
                        .flatMap(detalles -> {
                            existing.setNombreCliente(purchase.getNombreCliente());
                            existing.setDni(purchase.getDni());
                            existing.setMetodoPago(purchase.getMetodoPago());
                            existing.setTipoComprobante(purchase.getTipoComprobante());
                            existing.setDetalles(detalles);
                            existing.setTotal(calculateTotal(detalles));
                            existing.setUpdatedAt(LocalDateTime.now(ZONA_PERU));
                            return repository.save(existing);
                        }));
    }

    public Mono<Purchase> deleteLogical(String id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(notFound("Compra no encontrada")))
                .flatMap(p -> {
                    p.setStatus(false);
                    p.setDeletedAt(LocalDateTime.now(ZONA_PERU));
                    return repository.save(p);
                });
    }

    public Mono<Purchase> restore(String id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(notFound("Compra no encontrada")))
                .flatMap(p -> {
                    p.setStatus(true);
                    p.setRestoredAt(LocalDateTime.now(ZONA_PERU));
                    return repository.save(p);
                });
    }

    private Mono<List<PurchaseDetail>> completeDetails(List<PurchaseDetail> details) {
        return Flux.fromIterable(details)
                .flatMap(this::completeDetail)
                .collectList();
    }

    private Mono<PurchaseDetail> completeDetail(PurchaseDetail detail) {
        if (detail.getProductId() == null || detail.getProductId().isBlank()) {
            return Mono.error(badRequest("El productId es obligatorio en cada detalle"));
        }

        if (detail.getCantidad() == null || detail.getCantidad() <= 0) {
            return Mono.error(badRequest("La cantidad debe ser mayor que cero"));
        }

        return productRepository.findById(detail.getProductId())
                .switchIfEmpty(Mono.error(badRequest("Producto no encontrado: " + detail.getProductId())))
                .flatMap(product -> validateProductForPurchase(product)
                        .thenReturn(product))
                .map(product -> {
                    detail.setNombreProducto(product.getProductName());
                    detail.setPrecio(product.getUnitPrice());
                    return detail;
                });
    }

    private Mono<Void> validateProductForPurchase(Product product) {
        if (Boolean.FALSE.equals(product.getStatus())) {
            return Mono.error(badRequest("El producto esta inactivo: " + product.getId()));
        }

        if (product.getProductName() == null || product.getProductName().isBlank()) {
            return Mono.error(badRequest("El producto no tiene nombre registrado: " + product.getId()));
        }

        if (product.getUnitPrice() == null || product.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return Mono.error(badRequest("El producto no tiene precio valido: " + product.getId()));
        }

        return Mono.empty();
    }

    private BigDecimal calculateTotal(List<PurchaseDetail> details) {
        return details.stream()
                .map(detail -> detail.getPrecio().multiply(BigDecimal.valueOf(detail.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private ResponseStatusException validateHeader(Purchase purchase) {
        if (purchase.getNombreCliente() == null || purchase.getNombreCliente().isBlank()) {
            return badRequest("Nombre del cliente es obligatorio");
        }

        if (purchase.getDni() == null || !purchase.getDni().matches("\\d{8}")) {
            return badRequest("DNI invalido. Debe tener 8 digitos");
        }

        if (purchase.getMetodoPago() == null || purchase.getMetodoPago().isBlank()) {
            return badRequest("Metodo de pago obligatorio");
        }

        if (purchase.getDetalles() == null || purchase.getDetalles().isEmpty()) {
            return badRequest("Debe agregar al menos un detalle");
        }

        return null;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
