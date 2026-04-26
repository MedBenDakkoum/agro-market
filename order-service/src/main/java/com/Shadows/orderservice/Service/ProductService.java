package com.Shadows.orderservice.Service;


import com.Shadows.orderservice.dto.EnrichedProductDTO;
import com.Shadows.orderservice.dto.ProductDTO;
import com.Shadows.orderservice.dto.ProductRequest;
import com.Shadows.orderservice.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    Product createProduct(Product product);

    Product createProductWithBlockchainValidation(ProductRequest productRequest);

    List<Product> getAllProducts();

    Optional<Product> getProductById(Long id);

    Product updateProduct(Product product);

    void deleteProduct(Long id);

    List<Product> getProductsByAddedBy(String addedBy);

    Optional<ProductDTO> getEnrichedProductById(Long id);

    List<ProductDTO> getAllEnrichedProducts();

    Optional<EnrichedProductDTO> getProductWithTraceability(Long productId);
}
