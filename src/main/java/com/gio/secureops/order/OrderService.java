package com.gio.secureops.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gio.secureops.product.InsufficientStockException;
import com.gio.secureops.product.Product;
import com.gio.secureops.product.ProductNotFoundException;
import com.gio.secureops.product.ProductRepository;

@Service
public class OrderService {
    
    private OrderRepository orderRepository;
    private ProductRepository productRepository;
    private OrderMapper orderMapper;

    public OrderService(
        OrderRepository orderRepository,
        ProductRepository productRepository,
        OrderMapper orderMapper
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        Order order = Order.placeNew();
        
        for (PlaceOrderItemRequest item: request.items()) {
            Product product = productRepository.findById(item.productId())
                .orElseThrow(() -> new ProductNotFoundException(item.productId()));
            
            if (!product.hasEnoughStock(item.quantity())) {
                throw new InsufficientStockException(
                    item.productId(),
                    item.quantity(),
                    product.getStockQuantity()
                );
            }
            
            product.reduceStock(item.quantity());
            order.addItem(product, item.quantity());
        }

        Order savedOrder = orderRepository.save(order);

        return orderMapper.toResponse(savedOrder);
    }
}
