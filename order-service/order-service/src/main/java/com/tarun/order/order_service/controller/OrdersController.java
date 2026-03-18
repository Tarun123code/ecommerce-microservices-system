package com.tarun.order.order_service.controller;

import com.tarun.order.order_service.client.InventoryOpenFeignClient;
import com.tarun.order.order_service.dto.OrderRequestDto;
import com.tarun.order.order_service.service.OrdersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/core")
public class OrdersController {

    private final OrdersService ordersService;

    @GetMapping("/helloOrders")
    public String HelloOrders() {
        return "Hello from Orders Service";
    }

    @PostMapping("/create-order")
    public ResponseEntity<OrderRequestDto> createOrder(@RequestBody OrderRequestDto orderRequestsDto) {
        OrderRequestDto orderRequestDto1 = ordersService.createOrder(orderRequestsDto);
        return ResponseEntity.ok(orderRequestDto1);
    }

    @GetMapping
    public List<OrderRequestDto> getAllOrders() {
        return ordersService.getAllOrders();
    }

    @GetMapping("/{id}")
    public OrderRequestDto getOrderById(Long id) {
        return  ordersService.getOrderById(id);
    }

    @DeleteMapping("/cancelOrder")
    public ResponseEntity<OrderRequestDto> cancelOrder(@RequestBody OrderRequestDto orderRequestDto) {
        log.info("cancel order got hit");
        log.info(orderRequestDto.toString());
        OrderRequestDto orderRequestDto1 = ordersService.cancelOrder(orderRequestDto);
        return ResponseEntity.ok(orderRequestDto1);
    }
}
