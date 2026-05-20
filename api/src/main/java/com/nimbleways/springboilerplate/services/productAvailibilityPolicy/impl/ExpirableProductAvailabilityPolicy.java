package com.nimbleways.springboilerplate.services.productAvailibilityPolicy.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.implementations.StockService;
import com.nimbleways.springboilerplate.services.productAvailibilityPolicy.ProductAvailabilityPolicy;

@Service
public class ExpirableProductAvailabilityPolicy implements ProductAvailabilityPolicy{
	
	private final StockService stockService;
	private final ProductRepository productRepository;
	private final NotificationService notificationService;
	
	public ExpirableProductAvailabilityPolicy(
			StockService stockService,
			ProductRepository productRepository,
			NotificationService notificationService) {
		this.stockService = stockService;
		this.productRepository = productRepository;
		this.notificationService = notificationService;
	}

	@Override
	public boolean support(Product product) {
		// TODO Auto-generated method stub
		return product.getType().equals("EXPIRABLE");
	}

	@Override
	public void process(Product product) {
		// TODO Auto-generated method stub
		if (stockService.isAvailable(product) && product.getExpiryDate().isAfter(LocalDate.now())) {
			stockService.decreaseStock(product);
        } else {
            handleExpiredProduct(product);
        }
	}
	
	public void handleExpiredProduct(Product p) {
        if (stockService.isAvailable(p) && p.getExpiryDate().isAfter(LocalDate.now())) {
        	stockService.decreaseStock(p);
        } else {
        	notificationService.sendExpirationNotification(p.getName(), p.getExpiryDate());
            p.setAvailable(0);
            productRepository.save(p);
        }
    }

}
