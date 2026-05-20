package com.nimbleways.springboilerplate.services.implementations;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class StockService {
	
	private final ProductRepository productRepository;
	private final NotificationService notificationService;
	
	public StockService(
			ProductRepository productRepository,
			NotificationService notificationService) {
		this.productRepository = productRepository;
		this.notificationService = notificationService;
	}
	
	  public void notifyDelay(int leadTime, Product p) {
	        p.setLeadTime(leadTime);
	        productRepository.save(p);
	        notificationService.sendDelayNotification(leadTime, p.getName());
	    }
	  
	  public void decreaseStock(Product product) {
	        product.setAvailable(product.getAvailable() - 1);
	        productRepository.save(product);
	    }
	    
	  public Boolean isAvailable(Product product) {
	    	return product.getAvailable() > 0 ; 
	    }

}
