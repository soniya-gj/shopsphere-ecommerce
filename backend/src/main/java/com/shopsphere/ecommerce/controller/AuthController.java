package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.LoginRequest;
import com.shopsphere.ecommerce.dto.request.RegisterRequest;
import com.shopsphere.ecommerce.dto.response.AuthResponse;
import com.shopsphere.ecommerce.dto.response.UserResponse;
import com.shopsphere.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @Valid @RequestBody RegisterRequest request) {

        return userService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request) {

        return userService.login(request);
    }
}