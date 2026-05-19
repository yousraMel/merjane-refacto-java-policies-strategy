package com.nimbleways.springboilerplate.services.availability.impl;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.availability.ProductAvailabilityPolicy;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.implementations.StockService;

@Service
public class NormalProductAvailabilityPolicy implements ProductAvailabilityPolicy {

    private final StockService stockService;
    private final NotificationService notificationService;

    public NormalProductAvailabilityPolicy(
            StockService stockService,
            NotificationService notificationService
    ) {
        this.stockService = stockService;
        this.notificationService = notificationService;
    }

    @Override
    public boolean support(Product product) {
        return product.getType().equals("NORMAL");
    }

    @Override
    public void process(Product product) {

        if (stockService.isAvailable(product)) {
            stockService.decreaseStock(product);
        } else if (product.getLeadTime() > 0) {
            notificationService.sendDelayNotification(
                    product.getLeadTime(),
                    product.getName()
            );
        }
    }
}