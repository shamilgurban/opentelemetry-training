package az.kapitalbank.orderservice.service;

import az.kapitalbank.orderservice.dto.InventoryResponse;
import az.kapitalbank.orderservice.dto.OrderRequest;
import az.kapitalbank.orderservice.dto.OrderResponse;
import az.kapitalbank.orderservice.entity.Order;
import az.kapitalbank.orderservice.entity.OrderItem;
import az.kapitalbank.orderservice.mapper.OrderMapper;
import az.kapitalbank.orderservice.repository.OrderRepository;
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
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final WebClient webClient;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper, WebClient webClient) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.webClient = webClient;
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
        } else {
            throw new IllegalArgumentException("Product is not in stock.");
        }

        return orderMapper.mapToDto(savedOrder);
    }

}
