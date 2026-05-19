package com.nimbleways.springboilerplate.services.availability.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.services.availability.ProductAvailabilityPolicy;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;
import com.nimbleways.springboilerplate.services.implementations.StockService;

@Service
public class SeasonalProductAvailabilityPolicy implements ProductAvailabilityPolicy {

    private final StockService stockService;
    private final NotificationService notificationService;

    public SeasonalProductAvailabilityPolicy(
            StockService stockService,
            NotificationService notificationService
    ) {
        this.stockService = stockService;
        this.notificationService = notificationService;
    }

    @Override
    public boolean support(Product product) {
        return product.getType().equals("SEASONAL");
    }

    @Override
    public void process(Product product) {

        boolean inSeason =
                LocalDate.now().isAfter(product.getSeasonStartDate())
                && LocalDate.now().isBefore(product.getSeasonEndDate());

        if (inSeason && stockService.isAvailable(product)) {

            stockService.decreaseStock(product);

        } else if (LocalDate.now()
                .plusDays(product.getLeadTime())
                .isAfter(product.getSeasonEndDate())) {

            stockService.markOutOfStock(product);

            notificationService.sendOutOfStockNotification(
                    product.getName()
            );

        } else {

            notificationService.sendDelayNotification(
                    product.getLeadTime(),
                    product.getName()
            );
        }
    }
}