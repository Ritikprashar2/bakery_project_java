package com.bakery.bakery.service.interfaces;

import com.bakery.bakery.dto.UpdateProfileRequest;
import com.bakery.bakery.dto.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse getProfile(String email);

    UserResponse updateProfile(String email, UpdateProfileRequest request);

    List<UserResponse> getAllUsers();

    void deleteUser(Long userId);
}
