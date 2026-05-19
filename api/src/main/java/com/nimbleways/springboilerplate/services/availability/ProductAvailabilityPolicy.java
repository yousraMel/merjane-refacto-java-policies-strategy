package com.nimbleways.springboilerplate.services.availability;

import com.nimbleways.springboilerplate.entities.Product;

public interface ProductAvailabilityPolicy {

    boolean support(Product product);

    void process(Product product);
}