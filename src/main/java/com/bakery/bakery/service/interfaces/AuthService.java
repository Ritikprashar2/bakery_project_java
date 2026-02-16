package com.bakery.bakery.service.interfaces;

import com.bakery.bakery.dto.AuthRequest;
import com.bakery.bakery.dto.AuthResponse;
import com.bakery.bakery.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);
}
