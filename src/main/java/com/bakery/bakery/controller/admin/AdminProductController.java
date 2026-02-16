package com.bakery.bakery.controller.admin;

import com.bakery.bakery.dto.ProductResponse;
import com.bakery.bakery.service.interfaces.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse createProduct(@RequestParam String name,
                                         @RequestParam(required = false) String description,
                                         @RequestParam BigDecimal price,
                                         @RequestParam(required = false) Long quantity,
                                         @RequestParam(required = false) String category,
                                         @RequestParam(required = false) Boolean available,
                                         @RequestParam("image") MultipartFile image) {
        return productService.createProduct(name, description, price,quantity,category, available, image);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse updateProduct(@PathVariable Long id,
                                         @RequestParam String name,
                                         @RequestParam(required = false) String description,
                                         @RequestParam BigDecimal price,
                                         @RequestParam(required = false) Long quantity,
                                         @RequestParam(required = false) String category,
                                         @RequestParam(required = false) Boolean available,
                                         @RequestParam(value = "image", required = false) MultipartFile image) {
        return productService.updateProduct(id, name, description, price,quantity,category, available, image);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
