package com.vendacerta.product.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Product p where p.id = :id and p.active = true")
    Optional<Product> findActiveForUpdate(@org.springframework.data.repository.query.Param("id") Long id);

    Optional<Product> findByIdAndActiveTrue(Long id);

    Optional<Product> findByBarcode(String barcode);

    List<Product> findAllByActiveTrueOrderByNameAsc();

    List<Product> findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(String name);
}
