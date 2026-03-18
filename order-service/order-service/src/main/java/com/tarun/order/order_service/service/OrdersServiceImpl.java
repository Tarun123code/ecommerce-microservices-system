package com.tarun.order.order_service.service;

import com.tarun.order.order_service.client.InventoryOpenFeignClient;
import com.tarun.order.order_service.dto.OrderRequestDto;
import com.tarun.order.order_service.entity.OrderItem;
import com.tarun.order.order_service.entity.OrderStatus;
import com.tarun.order.order_service.entity.Orders;
import com.tarun.order.order_service.repository.OrdersRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdersServiceImpl implements OrdersService{

    private final OrdersRepository ordersRepository;
    private final ModelMapper modelMapper;
    private final InventoryOpenFeignClient inventoryOpenFeignClient;

    @Override
    public List<OrderRequestDto> getAllOrders() {
        log.info("Fetching all the Orders");
        List<Orders> orders = ordersRepository.findAll();
        return orders.stream().map(order -> modelMapper.map(order, OrderRequestDto.class)).toList();
    }

    @Override
    public OrderRequestDto getOrderById(Long id) {
        log.info("Fetching order with order id : {}", id);
        Orders order = ordersRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
        return modelMapper.map(order, OrderRequestDto.class);
    }

    @Override
//    @Retry(name = "inventoryRetry", fallbackMethod = "createOrderFallback")
    @RateLimiter(name="inventoryRateLimiter", fallbackMethod = "createOrderFallback")
    @CircuitBreaker(name="inventoryCircuitBreaker", fallbackMethod = "createOrderFallback")
    public OrderRequestDto createOrder(OrderRequestDto orderRequestDto) {
        log.info("Calling the createOrder method");
        Double totalPrice = inventoryOpenFeignClient.reduceStock(orderRequestDto);
        log.info("total price in order service: {}", totalPrice);

        Orders orders = modelMapper.map(orderRequestDto, Orders.class);
        for(OrderItem orderItem: orders.getItems()) {
            orderItem.setOrder(orders);
        }

        orders.setPrice(totalPrice);
        orders.setOrderStatus(OrderStatus.PLACED);

        Orders savedOrder = ordersRepository.save(orders);

        return  modelMapper.map(savedOrder, OrderRequestDto.class);
    }

    public ResponseEntity<Object> createOrderFallback(OrderRequestDto orderRequestDto, Throwable throwable) {
        log.error("fallback occurred due to : {}", throwable.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    @Override
    @Transactional
    public OrderRequestDto cancelOrder(OrderRequestDto orderRequestDto) {
        log.info("Calling the cancelOrder method");
        ResponseEntity<String> response = inventoryOpenFeignClient.restocking(orderRequestDto);
        log.info("Response from inventoryOpenFeignClient : {}", response.toString());

        Orders orders = ordersRepository.findById(orderRequestDto.getId()).orElseThrow(() -> new RuntimeException("Order is not found with id" + orderRequestDto.getId()));

        orders.setOrderStatus(OrderStatus.CANCELLED);

        Orders savedOrder = ordersRepository.save(orders);

        return  modelMapper.map(savedOrder, OrderRequestDto.class);
    }


}
