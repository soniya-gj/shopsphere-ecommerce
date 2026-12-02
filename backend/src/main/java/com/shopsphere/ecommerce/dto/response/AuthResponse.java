package com.shopsphere.ecommerce.dto.response;

public class AuthResponse {

    private String message;
    private String token;
    private String tokenType;
    private UserResponse user;

    public AuthResponse() {
    }

    public AuthResponse(
            String message,
            String token,
            String tokenType,
            UserResponse user) {

        this.message = message;
        this.token = token;
        this.tokenType = tokenType;
        this.user = user;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public UserResponse getUser() {
        return user;
    }
}