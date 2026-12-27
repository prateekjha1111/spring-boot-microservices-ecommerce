package com.prateek.order_service.service;

import com.prateek.order_service.dto.InventoryResponseDTO;
import com.prateek.order_service.dto.OrderLineItemsDTO;
import com.prateek.order_service.dto.OrderRequestDTO;
import com.prateek.order_service.event.OrderPlacedEvent;
import com.prateek.order_service.model.Order;
import com.prateek.order_service.model.OrderLineItems;
import com.prateek.order_service.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;
    private final Tracer tracer;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackMethod")
    @TimeLimiter(name = "inventory")
    public CompletableFuture<String> placeOrder(OrderRequestDTO orderRequestDTO) {
        // Capture the active HTTP request span and Spring Boot LaunchedClassLoader before switching threads
        Span parentSpan = tracer.currentSpan();
        ClassLoader springClassLoader = OrderService.class.getClassLoader();

        return CompletableFuture.supplyAsync(() -> {
            ClassLoader previousClassLoader = Thread.currentThread().getContextClassLoader();
            Thread.currentThread().setContextClassLoader(springClassLoader);
            try {
                List<OrderLineItems> orderLineItems = orderRequestDTO.getOrderLineItemsDtoList()
                        .stream()
                        .map(this::mapToEntity)
                        .toList();

                Order order = Order.builder()
                        .orderNumber(UUID.randomUUID().toString())
                        .orderLineItemsList(orderLineItems)
                        .build();

                List<String> skuCodes = order.getOrderLineItemsList().stream()
                        .map(OrderLineItems::getSkuCode)
                        .distinct()
                        .toList();

                Span inventoryServiceLookup = tracer.nextSpan(parentSpan).name("InventoryServiceLookup");

                try (Tracer.SpanInScope spanInScope = tracer.withSpan(inventoryServiceLookup.start())) {
                    InventoryResponseDTO[] inventoryResponseArray = restClient.get()
                            .uri("http://inventory-service/api/inventory",
                                    uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                            .retrieve()
                            .body(InventoryResponseDTO[].class);

                    boolean result = inventoryResponseArray != null
                            && inventoryResponseArray.length == skuCodes.size()
                            && Arrays.stream(inventoryResponseArray).allMatch(InventoryResponseDTO::isInStock);

                    if (result) {
                        orderRepository.save(order);
                        kafkaTemplate.sendDefault(new OrderPlacedEvent(order.getOrderNumber()));
                        return "Order Placed Successfully";
                    } else {
                        throw new IllegalArgumentException("Product is not in stock, please try again later");
                    }
                } finally {
                    inventoryServiceLookup.end();
                }
            } finally {
                Thread.currentThread().setContextClassLoader(previousClassLoader);
            }
        });
    }

    public CompletableFuture<String> fallbackMethod(OrderRequestDTO orderRequestDTO, Throwable throwable) {
        log.error("Fallback triggered for order due to: {}", throwable.getMessage(), throwable);
        return CompletableFuture.failedFuture(
                new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Oops! Something went wrong, please order after some time!")
        );
    }

    private OrderLineItems mapToEntity(OrderLineItemsDTO dto) {
        return OrderLineItems.builder()
                .skuCode(dto.getSkuCode())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .build();
    }
}