package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.productAvailibilityPolicy.impl.ExpirableProductAvailabilityPolicy;
import com.nimbleways.springboilerplate.services.productAvailibilityPolicy.impl.NormalProductAvailabilityPolicy;
import com.nimbleways.springboilerplate.services.productAvailibilityPolicy.impl.SeasonalProductAvailabilityPolicy;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

@ExtendWith(SpringExtension.class)
@UnitTest
public class MyUnitTests {

    @Mock
    private NotificationService notificationService;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private StockService stockService;
    @InjectMocks 
    private ProductService productService;
    
    @Test
    public void normalProduct_whenInStock_shouldDecreaseAvailableQuantity() {
        // GIVEN
        Product product = new Product(
                null,
                15,
                2,
                "NORMAL",
                "RJ45 Cable",
                null,
                null,
                null
        );

       
        StockService realStockService = new StockService(productRepository, notificationService);
        NormalProductAvailabilityPolicy policy = new NormalProductAvailabilityPolicy(realStockService);
//        Mockito.when(productRepository.save(product)).thenReturn(product);

        // WHEN
        policy.process(product);

        // THEN
        assertEquals(1, product.getAvailable());

        Mockito.verify(productRepository, Mockito.times(1))
                .save(product);

        Mockito.verify(notificationService, Mockito.never())
                .sendDelayNotification(Mockito.anyInt(), Mockito.anyString());
    }

    @Test
    public void normalProduct_whenOutOfStock_shouldNotifyDelay() {
        // GIVEN
        Product product =new Product(null, 15, 0, "NORMAL", "RJ45 Cable", null, null, null);

//        Mockito.when(productRepository.save(product)).thenReturn(product);

        StockService realStockService = new StockService(productRepository, notificationService);
        NormalProductAvailabilityPolicy policy = new NormalProductAvailabilityPolicy(realStockService);

        // WHEN
        policy.process(product);


        // THEN
        assertEquals(0, product.getAvailable());
        assertEquals(15, product.getLeadTime());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.times(1)).sendDelayNotification(product.getLeadTime(), product.getName());
    }

    @Test
    public void seasonalProduct_whenOutOfStockAndRestockDateInsideSeason_shouldNotifyDelay() {
        // GIVEN
        Product product = new Product(
                null,
                5,
                0,
                "SEASONAL",
                "Summer T-Shirt",
                null,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(10)
        );

//        Mockito.when(productRepository.save(product)).thenReturn(product);
        StockService realStockService = new StockService(productRepository, notificationService);
        SeasonalProductAvailabilityPolicy policy = new SeasonalProductAvailabilityPolicy(realStockService, productRepository, notificationService);

        // WHEN
        policy.process(product);

        // THEN
        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.times(1))
                .sendDelayNotification(product.getLeadTime(), product.getName());
        Mockito.verify(notificationService, Mockito.never())
                .sendOutOfStockNotification(product.getName());
    }

    @Test
    public void seasonalProduct_whenOutOfStockAndRestockDateAfterSeason_shouldNotifyOutOfStock() {
        // GIVEN
        Product product = new Product(
                null,
                15,
                0,
                "SEASONAL",
                "Summer T-Shirt",
                null,
                LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(5)
        );

//        Mockito.when(productRepository.save(product)).thenReturn(product);
        StockService realStockService = new StockService(productRepository, notificationService);
        SeasonalProductAvailabilityPolicy policy = new SeasonalProductAvailabilityPolicy(realStockService, productRepository, notificationService);

        // WHEN
        policy.process(product);

        // THEN
        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.times(1))
                .sendOutOfStockNotification(product.getName());
        Mockito.verify(notificationService, Mockito.never())
                .sendDelayNotification(product.getLeadTime(), product.getName());
    }

    @Test
    public void seasonalProduct_whenSeasonHasNotStartedYet_shouldNotifyOutOfStock() {
        // GIVEN
        Product product = new Product(
                null,
                5,
                0,
                "SEASONAL",
                "Winter Jacket",
                null,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(30)
        );

//        Mockito.when(productRepository.save(product)).thenReturn(product);
        StockService realStockService = new StockService(productRepository, notificationService);
        SeasonalProductAvailabilityPolicy policy = new SeasonalProductAvailabilityPolicy(realStockService, productRepository, notificationService);

        // WHEN
        policy.process(product);

        // THEN
        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.times(1))
                .sendOutOfStockNotification(product.getName());
    }

    @Test
    public void expirableProduct_whenNotExpired_shouldDecreaseAvailableQuantity() {
        // GIVEN
        Product product = new Product(
                null,
                5,
                2,
                "EXPIRABLE",
                "Milk",
                LocalDate.now().plusDays(10),
                null,
                null
        );

//        Mockito.when(productRepository.save(product)).thenReturn(product);
        StockService realStockService = new StockService(productRepository, notificationService);
        ExpirableProductAvailabilityPolicy policy = new ExpirableProductAvailabilityPolicy(realStockService, productRepository, notificationService);

        // WHEN
        policy.process(product);

        // THEN
        assertEquals(1, product.getAvailable());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.never())
                .sendExpirationNotification(product.getName(), product.getExpiryDate());
    }

    @Test
    public void expirableProduct_whenExpired_shouldNotifyExpiration() {
        // GIVEN
        Product product = new Product(
                null,
                5,
                2,
                "EXPIRABLE",
                "Milk",
                LocalDate.now().minusDays(1),
                null,
                null
        );

//        Mockito.when(productRepository.save(product)).thenReturn(product);
        StockService realStockService = new StockService(productRepository, notificationService);
        ExpirableProductAvailabilityPolicy policy = new ExpirableProductAvailabilityPolicy(realStockService, productRepository, notificationService);

        // WHEN
        policy.process(product);

        // THEN
        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository, Mockito.times(1)).save(product);
        Mockito.verify(notificationService, Mockito.times(1))
                .sendExpirationNotification(product.getName(), product.getExpiryDate());
    }
}