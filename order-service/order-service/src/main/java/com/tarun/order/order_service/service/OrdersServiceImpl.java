package com.tarun.order.order_service.service;

import com.tarun.order.order_service.client.InventoryOpenFeignClient;
import com.tarun.order.order_service.dto.OrderRequestDto;
import com.tarun.order.order_service.entity.OrderItem;
import com.tarun.order.order_service.entity.OrderStatus;
import com.tarun.order.order_service.entity.Orders;
import com.tarun.order.order_service.repository.OrdersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public OrderRequestDto createOrder(OrderRequestDto orderRequestDto) {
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


}
