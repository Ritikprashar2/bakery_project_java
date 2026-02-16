package com.bakery.bakery.service.interfaces;

import com.bakery.bakery.dto.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    List<ProductResponse> getAvailableProducts();

    List<ProductResponse> getAllProducts();

    ProductResponse createProduct(String name,
                                  String description,
                                  BigDecimal price,
                                  Long quantity,
                                  String category,
                                  Boolean available,
                                  MultipartFile image);

    ProductResponse updateProduct(Long id,
                                  String name,
                                  String description,
                                  BigDecimal price,
                                  Long quantity,
                                  String category,
                                  Boolean available,
                                  MultipartFile image);

    void deleteProduct(Long id);
}
