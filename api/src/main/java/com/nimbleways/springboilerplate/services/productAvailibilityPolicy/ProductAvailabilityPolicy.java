package com.nimbleways.springboilerplate.services.productAvailibilityPolicy;

import com.nimbleways.springboilerplate.entities.Product;

public interface ProductAvailabilityPolicy {
	
	boolean support(Product p);
	
	void process(Product product);
	
}
