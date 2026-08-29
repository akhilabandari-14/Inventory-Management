package com.example.inventory.service.impl;

import com.example.inventory.dto.ProductRequest;
import com.example.inventory.dto.ProductResponse;
import com.example.inventory.dto.StockRequest;
import com.example.inventory.entity.Product;
import com.example.inventory.exception.DuplicateResourceException;
import com.example.inventory.exception.InsufficientStockException;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductResponse createProduct(ProductRequest productRequest) {

        if (productRepository.existsByName(productRequest.getName())) {
            throw new DuplicateResourceException(
                    "Product with name '" + productRequest.getName() + "' already exists"
            );
        }

        Product product = new Product();
        product.setName(productRequest.getName());
        product.setCategory(productRequest.getCategory());
        product.setPrice(productRequest.getPrice());
        product.setQuantity(productRequest.getQuantity());

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

    @Override
    public ProductResponse updateProduct(
            Long id,
            ProductRequest productRequest
    ) {

        Product product = findProductById(id);

        if (!product.getName().equals(productRequest.getName())
                && productRepository.existsByName(productRequest.getName())) {

            throw new DuplicateResourceException(
                    "Product with name '" + productRequest.getName() + "' already exists"
            );
        }

        product.setName(productRequest.getName());
        product.setCategory(productRequest.getCategory());
        product.setPrice(productRequest.getPrice());
        product.setQuantity(productRequest.getQuantity());

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public ProductResponse getProductById(Long id) {

        Product product = findProductById(id);

        return mapToResponse(product);
    }

    @Override
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse increaseStock(
            Long id,
            StockRequest stockRequest
    ) {

        Product product = findProductById(id);

        product.setQuantity(
                product.getQuantity() + stockRequest.getQuantity()
        );

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public ProductResponse decreaseStock(
            Long id,
            StockRequest stockRequest
    ) {

        Product product = findProductById(id);

        if (product.getQuantity() < stockRequest.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock. Available quantity: "
                            + product.getQuantity()
            );
        }

        product.setQuantity(
                product.getQuantity() - stockRequest.getQuantity()
        );

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public List<ProductResponse> getLowStockProducts() {

        return productRepository.findByQuantityLessThan(5)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Product findProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        )
                );
    }

    private ProductResponse mapToResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getQuantity()
        );
    }
}