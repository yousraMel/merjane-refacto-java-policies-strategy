package com.nimbleways.springboilerplate.services.productAvailibilityPolicy.impl;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.implementations.StockService;
import com.nimbleways.springboilerplate.services.productAvailibilityPolicy.ProductAvailabilityPolicy;

@Service
public class NormalProductAvailabilityPolicy implements ProductAvailabilityPolicy{
	
	private final StockService stockService;
	
	public NormalProductAvailabilityPolicy(StockService stockService) {
		this.stockService = stockService;
	}

	@Override
	public boolean support(Product product) {
		// TODO Auto-generated method stub
		return product.getType().equals("NORMAL");
	}

	@Override
	public void process(Product product) {
		// TODO Auto-generated method stub
		 if (stockService.isAvailable(product)) {
			 stockService.decreaseStock(product);
	        } else {
	            int leadTime = product.getLeadTime();
	            if (leadTime > 0) {
	            	stockService.notifyDelay(leadTime, product);
	            }
	        }
	}

}
