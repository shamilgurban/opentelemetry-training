package az.kapitalbank.productservice.repository;

import az.kapitalbank.productservice.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {
}