package com.bakery.bakery.service.impl;

import com.bakery.bakery.exception.BadRequestException;
import com.bakery.bakery.service.interfaces.ImageStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {

    @Value("${app.upload.product-dir:media/products}")
    private String productUploadDir;

    @Value("${app.upload.product-url-prefix:/media/products/}")
    private String productUrlPrefix;

    @Override
    public String storeProductJpg(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Product image is required");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);

        boolean isJpgExt = originalName.endsWith(".jpg") || originalName.endsWith(".jpeg");
        boolean isPngExt = originalName.endsWith(".png");

        boolean isJpgContent = contentType.equals("image/jpeg") || contentType.equals("image/jpg") || contentType.equals("image/pjpeg");
        boolean isPngContent = contentType.equals("image/png");

        boolean isValidExt = isJpgExt || isPngExt;
        boolean isValidContent = isJpgContent || isPngContent;

        if (!isValidExt || !isValidContent) {
            throw new BadRequestException("Only JPG/JPEG/PNG image upload is allowed");
        }


        try {
            Path uploadPath = Path.of(productUploadDir);
            Files.createDirectories(uploadPath);

            String extension = isPngExt ? ".png" : ".jpg";
            String filename = UUID.randomUUID() + extension;
            Path target = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            return productUrlPrefix + filename;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store product image");
        }
    }
}
