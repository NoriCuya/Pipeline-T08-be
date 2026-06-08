package pe.edu.vallegrande.losreyes.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.losreyes.model.Product;
import reactor.core.publisher.Flux;

@Repository
public interface ProductRepository extends ReactiveMongoRepository<Product, String> {

    Flux<Product> findByStatus(Boolean status);

    Flux<Product> findByProductNameContainingIgnoreCase(String productName);

    Flux<Product> findByStatusAndProductNameContainingIgnoreCase(Boolean status, String productName);

    Flux<Product> findByStatusAndStockGreaterThanEqual(Boolean status, Integer stock);
}
