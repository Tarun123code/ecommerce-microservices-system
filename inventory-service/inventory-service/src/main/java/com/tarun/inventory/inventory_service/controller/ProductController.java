package com.tarun.inventory.inventory_service.controller;

import com.tarun.inventory.inventory_service.client.OrdersFeignClient;
import com.tarun.inventory.inventory_service.dto.OrderRequestDto;
import com.tarun.inventory.inventory_service.dto.ProductDto;
import com.tarun.inventory.inventory_service.service.ProductService;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;

    private final OrdersFeignClient ordersFeignClient;

    @GetMapping("/fetchOrders")
    public String fetchFromOrdersService() {
        // Using rest client
        //ServiceInstance orderService = discoveryClient.getInstances("order-service").get(0);
        //return restClient.get().uri(orderService.getUri()+"/orders/core/helloOrders").retrieve().body(String.class);

        //Using Feign client
        return ordersFeignClient.helloOrders();
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllInventory() {
        List<ProductDto> inventories = productService.getAllInventory();
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/{id}")
    public  ResponseEntity<ProductDto> getInventoryById(Long id) {
        ProductDto inventory = productService.getProductById(id);
        return  ResponseEntity.ok(inventory);
    }

    @PutMapping("/reduce-stock")
    public ResponseEntity<Double> reduceStocks(@RequestBody OrderRequestDto orderRequestDto) {
        Double totalPrice = productService.reduceStock(orderRequestDto);
        return ResponseEntity.ok(totalPrice);
    }

    @PutMapping("/re-stocking")
    public ResponseEntity<String> restocking(@RequestBody OrderRequestDto orderRequestDto) {
        return productService.restocking(orderRequestDto);
    }
}
