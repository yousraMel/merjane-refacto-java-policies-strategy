package com.nimbleways.springboilerplate.services.productAvailibilityPolicy.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.implementations.StockService;
import com.nimbleways.springboilerplate.services.productAvailibilityPolicy.ProductAvailabilityPolicy;

@Service
public class SeasonalProductAvailabilityPolicy implements ProductAvailabilityPolicy{
	
	private final StockService stockService;
	private final ProductRepository productRepository;
	private final NotificationService notificationService;
	
	public SeasonalProductAvailabilityPolicy(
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
		return product.getType().equals("SEASONAL");
	}

	@Override
	public void process(Product product) {
		// TODO Auto-generated method stub
		  if (LocalDate.now().isAfter(product.getSeasonStartDate())
	                && LocalDate.now().isBefore(product.getSeasonEndDate())
	                && stockService.isAvailable(product)) {
			  stockService.decreaseStock(product);
	        } else {
	            handleSeasonalProduct(product);
	        }
	}
	
	 public void handleSeasonalProduct(Product p) {
	        if (LocalDate.now().plusDays(p.getLeadTime()).isAfter(p.getSeasonEndDate())) {
	        	notificationService.sendOutOfStockNotification(p.getName());
	            p.setAvailable(0);
	            productRepository.save(p);
	        } else if (p.getSeasonStartDate().isAfter(LocalDate.now())) {
	        	notificationService.sendOutOfStockNotification(p.getName());
	        	productRepository.save(p);
	        } else {
	        	stockService.notifyDelay(p.getLeadTime(), p);
	        }
	    }


}
