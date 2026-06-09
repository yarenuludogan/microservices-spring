package com.turkcell.order_service.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.turkcell.order_service.entity.Order;
import com.turkcell.order_service.entity.OrderLineItem;
import com.turkcell.order_service.event.OrderCreatedEvent;
import com.turkcell.order_service.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(OrderRepository orderRepository, OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        validate(request);

        List<OrderLineItem> items = request.products().stream()
                .map(item -> new OrderLineItem(item.productId(), item.quantity()))
                .toList();

        Order order = Order.create(items);
        orderRepository.save(order);

        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID(),
                order.getId(),
                order.getCreatedAt(),
                order.getItems().stream()
                        .map(item -> new OrderCreatedEvent.OrderItem(item.getProductId(), item.getQuantity()))
                        .toList());

        orderEventPublisher.publish(event);

        return OrderResponse.from(order);
    }

    private void validate(CreateOrderRequest request) {
        if (request == null || request.products() == null || request.products().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one product is required");
        }

        for (OrderItemRequest item : request.products()) {
            if (item.productId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product id is required");
            }
            if (item.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
            }
        }
    }

    public record CreateOrderRequest(List<OrderItemRequest> products) {
    }

    public record OrderItemRequest(UUID productId, int quantity) {
    }

    public record OrderResponse(UUID id, String status, List<OrderItemResponse> products) {

        static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(),
                    order.getStatus(),
                    order.getItems().stream()
                            .map(item -> new OrderItemResponse(item.getProductId(), item.getQuantity()))
                            .toList());
        }
    }

    public record OrderItemResponse(UUID productId, int quantity) {
    }
}
