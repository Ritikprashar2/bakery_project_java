package com.bakery.bakery.service.impl;

import com.bakery.bakery.dto.UpdateProfileRequest;
import com.bakery.bakery.dto.UserResponse;
import com.bakery.bakery.entity.User;
import com.bakery.bakery.exception.ResourceNotFoundException;
import com.bakery.bakery.mapper.EntityMapper;
import com.bakery.bakery.repository.UserRepository;
import com.bakery.bakery.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse getProfile(String email) {
        return EntityMapper.toUserResponse(getUserByEmail(email));
    }

    @Override
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = getUserByEmail(email);
        user.setFullName(request.fullName());
        user.setPhone(request.phone());
        user.setAddress(request.address());
        user.setUpdatedAt(LocalDateTime.now());
        return EntityMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(EntityMapper::toUserResponse).toList();
    }

    @Override
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        userRepository.deleteById(userId);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
