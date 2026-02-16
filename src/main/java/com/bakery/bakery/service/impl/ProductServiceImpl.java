package com.bakery.bakery.service.impl;

import com.bakery.bakery.dto.ProductResponse;
import com.bakery.bakery.entity.Product;
import com.bakery.bakery.exception.BadRequestException;
import com.bakery.bakery.exception.ResourceNotFoundException;
import com.bakery.bakery.mapper.EntityMapper;
import com.bakery.bakery.repository.ProductRepository;
import com.bakery.bakery.service.interfaces.ImageStorageService;
import com.bakery.bakery.service.interfaces.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ImageStorageService imageStorageService;

    @Override
    public List<ProductResponse> getAvailableProducts() {
        return productRepository.findByAvailableTrue().stream().map(EntityMapper::toProductResponse).toList();
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream().map(EntityMapper::toProductResponse).toList();
    }

    @Override
    public ProductResponse createProduct(String name,
                                         String description,
                                         BigDecimal price,
                                         Long quantity,
                                         String category,
                                         Boolean available,
                                         MultipartFile image) {
        validateProductFields(name, price);

        String imageUrl = imageStorageService.storeProductJpg(image);

        Product product = Product.builder()
                .name(name)
                .description(description)
                .price(price)
                .quantity(quantity)
                .category(category)
                .imageUrl(imageUrl)
                .available(available == null || available)
                .build();

        return EntityMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse updateProduct(Long id,
                                         String name,
                                         String description,
                                         BigDecimal price,
                                         Long quantity,
                                         String category,
                                         Boolean available,
                                         MultipartFile image) {
        validateProductFields(name, price);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setCategory(category);
        if (available != null) {
            product.setAvailable(available);
        }

        if (image != null && !image.isEmpty()) {
            product.setImageUrl(imageStorageService.storeProductJpg(image));
        }

        return EntityMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found");
        }
        productRepository.deleteById(id);
    }

    private void validateProductFields(String name, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Product name is required");
        }
        if (price == null || price.signum() < 0) {
            throw new BadRequestException("Product price must be zero or positive");
        }
    }
}
