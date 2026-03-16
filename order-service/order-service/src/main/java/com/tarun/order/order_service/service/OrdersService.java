package com.tarun.order.order_service.service;

import com.tarun.order.order_service.dto.OrderRequestDto;

import java.util.List;

public interface OrdersService {

    public List<OrderRequestDto> getAllOrders();

    public OrderRequestDto getOrderById(Long id);

    public OrderRequestDto createOrder(OrderRequestDto orderRequestsDto);
}
