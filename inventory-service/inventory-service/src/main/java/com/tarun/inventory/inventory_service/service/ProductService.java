package com.tarun.inventory.inventory_service.service;

import com.tarun.inventory.inventory_service.dto.OrderRequestDto;
import com.tarun.inventory.inventory_service.dto.ProductDto;
import com.tarun.inventory.inventory_service.entity.Product;
import com.tarun.inventory.inventory_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;


public interface ProductService {

    public List<ProductDto> getAllInventory();

    public ProductDto getProductById(Long id);

    public Double reduceStock(OrderRequestDto orderRequestDto);

    public ResponseEntity<String> restocking(OrderRequestDto orderRequestDto);

}
