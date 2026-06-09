package com.turkcell.product_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.turkcell.product_service.entity.ProcessedEvent;
import com.turkcell.product_service.event.OrderCreatedEvent;
import com.turkcell.product_service.repository.ProcessedEventRepository;
import com.turkcell.product_service.repository.ProductRepository;

@Service
public class ProductStockService {

    private static final Logger log = LoggerFactory.getLogger(ProductStockService.class);

    private final ProductRepository productRepository;
    private final ProcessedEventRepository processedEventRepository;

    public ProductStockService(
            ProductRepository productRepository,
            ProcessedEventRepository processedEventRepository) {
        this.productRepository = productRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public void process(OrderCreatedEvent event) {
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("OrderCreatedEvent already processed, skipping. eventId={}", event.eventId());
            return;
        }

        log.info("Processing OrderCreatedEvent. eventId={}, orderId={}, itemCount={}",
                event.eventId(), event.orderId(), event.products().size());

        for (OrderCreatedEvent.OrderItem item : event.products()) {
            var product = productRepository.findById(item.productId())
                    .orElseThrow(() -> new IllegalStateException("Product not found: " + item.productId()));

            product.decreaseStock(item.quantity());
            log.info("Stock decreased. productId={}, quantity={}, remainingStock={}",
                    item.productId(), item.quantity(), product.getStockQuantity());
        }

        processedEventRepository.save(new ProcessedEvent(event.eventId()));
        log.info("OrderCreatedEvent processed successfully. eventId={}, orderId={}", event.eventId(), event.orderId());
    }
}
