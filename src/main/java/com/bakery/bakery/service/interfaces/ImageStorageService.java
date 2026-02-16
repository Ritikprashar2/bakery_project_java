package com.bakery.bakery.service.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {
    String storeProductJpg(MultipartFile file);
}
