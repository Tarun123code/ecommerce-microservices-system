package com.tarun.inventory.inventory_service.repository;

import com.tarun.inventory.inventory_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product, Long> {
}
