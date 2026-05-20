package com.nimbleways.springboilerplate.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.productAvailibilityPolicy.ProductAvailabilityPolicy;

@Service
public class ProductService {
	
    private final List<ProductAvailabilityPolicy> policies;

    public ProductService(List<ProductAvailabilityPolicy> policies) {
        this.policies = policies;
    }
    
    public void processProduct(Product product) {
    	
    	 ProductAvailabilityPolicy policy = policies.stream()
                 .filter(p -> p.support(product))
                 .findFirst()
                 .orElseThrow();

         policy.process(product);
    }
}