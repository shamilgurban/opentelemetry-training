package az.kapitalbank.productservice.service;


import az.kapitalbank.productservice.dto.ProductRequest;
import az.kapitalbank.productservice.dto.ProductResponse;
import az.kapitalbank.productservice.exception.ResourceNotFoundException;
import az.kapitalbank.productservice.mapper.ProductMapper;
import az.kapitalbank.productservice.model.Product;
import az.kapitalbank.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProductService {

    private final ProductMapper productMapper;

    private final ProductRepository productRepository;

    public ProductService(ProductMapper productMapper, ProductRepository productRepository) {
        this.productMapper = productMapper;
        this.productRepository = productRepository;
    }


    public ProductResponse save(ProductRequest productRequest) {
        Product product = productMapper.map(productRequest);

        return productMapper.mapToResponse(productRepository.save(product));
    }

    public List<ProductResponse> findAll() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    public ProductResponse findById(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        return productMapper.mapToResponse(product);
    }

    public ProductResponse update(String id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        productMapper.update(product, request);

        Product updatedProduct = productRepository.save(product);

        log.info("Product saved with id: {}", product.getId());

        return productMapper.mapToResponse(updatedProduct);
    }

    public void deleteById(String id) {
        productRepository.deleteById(id);

        log.info("Product deleted with id: {}", id);
    }

}
