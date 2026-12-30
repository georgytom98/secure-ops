package com.gio.secureops.order;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gio.secureops.product.InsufficientStockException;
import com.gio.secureops.product.Product;
import com.gio.secureops.product.ProductNotFoundException;
import com.gio.secureops.product.ProductRepository;

@Service
public class OrderService {

    private static final Logger log =
        LoggerFactory.getLogger(OrderService.class);
    
    private OrderRepository orderRepository;
    private ProductRepository productRepository;
    private OrderMapper orderMapper;
    private ApplicationEventPublisher eventPublisher;

    public OrderService(
        OrderRepository orderRepository,
        ProductRepository productRepository,
        OrderMapper orderMapper,
        ApplicationEventPublisher eventPublisher
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        Order order = Order.placeNew();
        
        for (PlaceOrderItemRequest item: request.items()) {
            Product product = productRepository.findById(item.productId())
                .orElseThrow(() -> new ProductNotFoundException(item.productId()));
            
            if (!product.hasEnoughStock(item.quantity())) {
                log.warn("Order placement rejected due to insufficent stock: productId={}, requestedQuantity={}, availableQuantity={}",
                    product.getId(),
                    item.quantity(),
                    product.getStockQuantity()
                );
                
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

        log.info("Order placed: orderId={}, itemCount={}, totalAmount={}",
            savedOrder.getId(),
            savedOrder.getItems().size(),
            savedOrder.getTotalAmount()
        );
    
        eventPublisher.publishEvent(new OrderPlacedEvent(
            savedOrder.getId(),
            savedOrder.getItems().size(),
            savedOrder.getTotalAmount(),
            savedOrder.getCreatedAt()
        ));

        return orderMapper.toResponse(savedOrder);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true)
    public List<OrderResponse> findAllResponses() {
        return orderRepository.findAll()
            .stream()
            .map(orderMapper::toResponse)
            .toList();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true)
    public OrderResponse getResponseById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException(id));
        return orderMapper.toResponse(order);
    }
}
