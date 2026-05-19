package com.nimbleways.springboilerplate.services.availability.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.availability.ProductAvailabilityPolicy;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.implementations.StockService;

@Service
public class ExpirableProductAvailabilityPolicy implements ProductAvailabilityPolicy {

    private final StockService stockService;
    private final NotificationService notificationService;

    public ExpirableProductAvailabilityPolicy(
            StockService stockService,
            NotificationService notificationService
    ) {
        this.stockService = stockService;
        this.notificationService = notificationService;
    }

    @Override
    public boolean support(Product product) {
        return product.getType().equals("EXPIRABLE");
    }

    @Override
    public void process(Product product) {

        boolean notExpired =
                product.getExpiryDate().isAfter(LocalDate.now());

        if (stockService.isAvailable(product) && notExpired) {

            stockService.decreaseStock(product);

        } else {

            stockService.markOutOfStock(product);

            notificationService.sendExpirationNotification(
                    product.getName(),
                    product.getExpiryDate()
            );
        }
    }
}