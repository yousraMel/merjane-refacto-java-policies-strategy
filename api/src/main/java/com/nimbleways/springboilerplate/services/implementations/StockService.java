package com.nimbleways.springboilerplate.services.implementations;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class StockService {

    private final ProductRepository productRepository;

    public StockService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void decreaseStock(Product product) {
        product.setAvailable(product.getAvailable() - 1);
        productRepository.save(product);
    }

    public boolean isAvailable(Product product) {
        return product.getAvailable() > 0;
    }

    public void markOutOfStock(Product product) {
        product.setAvailable(0);
        productRepository.save(product);
    }
}