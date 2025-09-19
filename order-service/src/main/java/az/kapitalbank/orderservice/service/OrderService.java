package az.kapitalbank.orderservice.service;

import az.kapitalbank.orderservice.dto.InventoryResponse;
import az.kapitalbank.orderservice.dto.OrderRequest;
import az.kapitalbank.orderservice.dto.OrderResponse;
import az.kapitalbank.orderservice.entity.Order;
import az.kapitalbank.orderservice.entity.OrderItem;
import az.kapitalbank.orderservice.mapper.OrderMapper;
import az.kapitalbank.orderservice.metrics.OrderServiceMetrics;
import az.kapitalbank.orderservice.repository.OrderRepository;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final WebClient webClient;
    private final OrderServiceMetrics orderServiceMetrics;

    public OrderService(OrderRepository orderRepository,
                        OrderMapper orderMapper,
                        WebClient webClient,
                        OrderServiceMetrics orderServiceMetrics) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.webClient = webClient;
        this.orderServiceMetrics = orderServiceMetrics;
    }

    public OrderResponse placeOrder(OrderRequest request) {
        Order order = orderMapper.map(request);
        Order savedOrder;

        order.getItems().forEach(orderItem -> orderItem.setOrder(order));

        order.setOrderNumber(UUID.randomUUID().toString());

        List<String> skuCodes = order.getItems().stream()
                .map(OrderItem::getSkuCode)
                .toList();

        var inventoryResponses = Arrays.stream(Objects.requireNonNull(webClient.get()
                .uri("http://inventory-service:8186/api/v1/inventory",
                        uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .block())).map(InventoryResponse::getSkuCode).collect(Collectors.toSet());

        boolean allProductsInStock = inventoryResponses.containsAll(skuCodes);

        if (allProductsInStock) {
            savedOrder = orderRepository.save(order);
            notifyCustomer(savedOrder.getOrderNumber());
            log.info("Placed order {}", order.getOrderNumber());
            orderServiceMetrics.recordOrder("Pending");
        } else {
            orderServiceMetrics.recordOrder("Failed");
            log.info("Order {} not in inventory", order.getOrderNumber());
            throw new IllegalArgumentException("Product is not in stock.");
        }

        return orderMapper.mapToDto(savedOrder);
    }

    @WithSpan
    private void notifyCustomer(@SpanAttribute("number") String orderNumber) {
        try {
            Thread.sleep(1000);
            Span.current().setAttribute("status", "pending");
            Span.current().addEvent("Order completed and sent to email for orderNumber: " + orderNumber);
        }
        catch (InterruptedException e) {
            Span.current().setAttribute("status", "failed");
            Thread.currentThread().interrupt();
        }
    }
}