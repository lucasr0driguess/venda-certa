package com.vendacerta.product.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByIdAndActiveTrue(Long id);

    Optional<Product> findByBarcode(String barcode);

    List<Product> findAllByActiveTrueOrderByNameAsc();

    List<Product> findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(String name);
}
