package com.tarun.order.order_service.service;

import com.tarun.order.order_service.dto.OrderRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface OrdersService {

    public List<OrderRequestDto> getAllOrders();

    public OrderRequestDto getOrderById(Long id);

    public OrderRequestDto createOrder(OrderRequestDto orderRequestsDto);

    public OrderRequestDto cancelOrder(OrderRequestDto orderRequestDto);
}
