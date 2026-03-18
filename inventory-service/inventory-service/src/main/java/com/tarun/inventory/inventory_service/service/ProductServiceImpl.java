package com.tarun.inventory.inventory_service.service;

import com.tarun.inventory.inventory_service.dto.OrderRequestDto;
import com.tarun.inventory.inventory_service.dto.OrderRequestItemDto;
import com.tarun.inventory.inventory_service.dto.ProductDto;
import com.tarun.inventory.inventory_service.entity.Product;
import com.tarun.inventory.inventory_service.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService{

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<ProductDto> getAllInventory() {
        log.info("Fetching all inventory items");
        List<Product> inventories = productRepository.findAll();
        return inventories.stream().map(product -> modelMapper.map(product, ProductDto.class)).toList();
    }

    @Override
    public ProductDto getProductById(Long id) {
        log.info("Fetching product with id :{}", id);
        Optional<Product> inventory = productRepository.findById(id);
        return inventory.map(item -> modelMapper.map(item, ProductDto.class)).orElseThrow(() -> new RuntimeException("Inventory not found"));
    }

    @Override
    @Transactional
    public Double reduceStock(OrderRequestDto orderRequestDto) {
        log.info("Reducing the stocks");
        Double totalPrice = 0.0;
        for(OrderRequestItemDto orderRequestItemDto: orderRequestDto.getItems()) {
            Long productId = orderRequestItemDto.getProductId();
            Integer quantity = orderRequestItemDto.getQuantity();

            Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found with id: "+ productId));

            if(product.getStock() < quantity) {
                throw new RuntimeException("Product cannot be fulfilled for given quantity");
            }

            log.info("current stock is {}", product.getStock());
            log.info("quantity ordered : {}", quantity);
            product.setStock(product.getStock() - quantity);
            log.info("Current Quantity : {}", product.getStock());
            productRepository.save(product);
            totalPrice += quantity*product.getPrice();
            log.info("total price : {}", totalPrice);
        }

        return totalPrice;
    }

    @Override
    @Transactional
    public ResponseEntity<String> restocking(OrderRequestDto orderRequestDto) {
        log.info("Restocking the stocks");

        for(OrderRequestItemDto orderRequestItemDto: orderRequestDto.getItems()) {
            Long productId = orderRequestItemDto.getProductId();
            Integer quantity = orderRequestItemDto.getQuantity();

            Product product = productRepository.findById(productId).orElseThrow(() -> new RuntimeException("Product not found with id: "+ productId));

            log.info("Current stock is : {}", product.getStock());
            log.info("cancelled order quantity : {}", quantity);

            product.setStock(product.getStock() + quantity);

            log.info("Updated stock is : {}", product.getStock());
            productRepository.save(product);
        }
        return ResponseEntity.ok("Product has been cancelled successfully!");
    }
}
