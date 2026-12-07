package com.vendacerta.product.model;

import com.vendacerta.product.controller.ProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(ProductCommand command) {
        ensureBarcodeAvailable(command.barcode(), null);
        Product product = new Product(
                command.name(),
                command.barcode(),
                command.description(),
                command.price(),
                command.minimumStock()
        );
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductCommand command) {
        Product product = findActiveForUpdate(id);
        ensureBarcodeAvailable(command.barcode(), id);
        product.update(
                command.name(),
                command.barcode(),
                command.description(),
                command.price(),
                command.minimumStock()
        );
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(findActive(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(String search) {
        List<Product> products = search == null || search.isBlank()
                ? productRepository.findAllByActiveTrueOrderByNameAsc()
                : productRepository.findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(search.trim());
        return products.stream().map(ProductResponse::from).toList();
    }

    @Transactional
    public void delete(Long id) {
        Product product = findActiveForUpdate(id);
        product.deactivate();
        productRepository.save(product);
    }

    private Product findActive(Long id) {
        return productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Product findActiveForUpdate(Long id) {
        return productRepository.findActiveForUpdate(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private void ensureBarcodeAvailable(String barcode, Long currentProductId) {
        if (barcode == null || barcode.isBlank()) {
            return;
        }
        productRepository.findByBarcode(barcode.trim()).ifPresent(product -> {
            if (currentProductId == null || !Objects.equals(product.getId(), currentProductId)) {
                throw new DuplicateBarcodeException(barcode.trim());
            }
        });
    }
}
