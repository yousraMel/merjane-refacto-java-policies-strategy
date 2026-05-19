package com.nimbleways.springboilerplate.services.implementations;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.dto.product.ProcessOrderResponse;
import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;


@Service
public class OrderService {

    private final ProductService productService;
    private final OrderRepository orderRepository;

    public OrderService(
            ProductService productService,
            OrderRepository orderRepository
    ) {
        this.productService = productService;
        this.orderRepository = orderRepository;
    }

    public ProcessOrderResponse processOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).get();

        Set<Product> products = order.getItems();

        for (Product product : products) {
        	productService.processProduct(product);
        }

        return new ProcessOrderResponse(order.getId());
    }

   
}