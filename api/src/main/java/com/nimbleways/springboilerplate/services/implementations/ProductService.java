package com.nimbleways.springboilerplate.services.implementations;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class ProductService {

    @Autowired
    ProductRepository pr;

    @Autowired
    NotificationService ns;

    public void notifyDelay(int leadTime, Product p) {
        p.setLeadTime(leadTime);
        pr.save(p);
        ns.sendDelayNotification(leadTime, p.getName());
    }

    public void handleSeasonalProduct(Product p) {
        if (LocalDate.now().plusDays(p.getLeadTime()).isAfter(p.getSeasonEndDate())) {
            ns.sendOutOfStockNotification(p.getName());
            p.setAvailable(0);
            pr.save(p);
        } else if (p.getSeasonStartDate().isAfter(LocalDate.now())) {
            ns.sendOutOfStockNotification(p.getName());
            pr.save(p);
        } else {
            notifyDelay(p.getLeadTime(), p);
        }
    }

    public void handleExpiredProduct(Product p) {
        if (isAvailable(p) && p.getExpiryDate().isAfter(LocalDate.now())) {
            p.setAvailable(p.getAvailable() - 1);
            pr.save(p);
        } else {
            ns.sendExpirationNotification(p.getName(), p.getExpiryDate());
            p.setAvailable(0);
            pr.save(p);
        }
    }
    
    public void processProduct(Product product) {
        if (product.getType().equals("NORMAL")) {
            processNormalProduct(product);
        } else if (product.getType().equals("SEASONAL")) {
            processSeasonalProduct(product);
        } else if (product.getType().equals("EXPIRABLE")) {
            processExpirableProduct(product);
        }
    }

    private void processNormalProduct(Product product) {
        if (isAvailable(product)) {
            decreaseStock(product);
        } else {
            int leadTime = product.getLeadTime();
            if (leadTime > 0) {
                notifyDelay(leadTime, product);
            }
        }
    }

    private void processSeasonalProduct(Product product) {
        if (LocalDate.now().isAfter(product.getSeasonStartDate())
                && LocalDate.now().isBefore(product.getSeasonEndDate())
                && isAvailable(product)) {
            decreaseStock(product);
        } else {
            handleSeasonalProduct(product);
        }
    }

    private void processExpirableProduct(Product product) {
        if (isAvailable(product) && product.getExpiryDate().isAfter(LocalDate.now())) {
            decreaseStock(product);
        } else {
            handleExpiredProduct(product);
        }
    }

    private void decreaseStock(Product product) {
        product.setAvailable(product.getAvailable() - 1);
        pr.save(product);
    }
    
    private Boolean isAvailable(Product product) {
    	return product.getAvailable() > 0 ; 
    }
}