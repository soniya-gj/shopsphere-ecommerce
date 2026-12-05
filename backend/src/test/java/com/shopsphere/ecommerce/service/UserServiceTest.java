
package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.LoginRequest;
import com.shopsphere.ecommerce.dto.request.RegisterRequest;
import com.shopsphere.ecommerce.dto.response.UserResponse;
import com.shopsphere.ecommerce.entity.User;
import com.shopsphere.ecommerce.exception.ConflictException;
import com.shopsphere.ecommerce.exception.InvalidCredentialsException;
import com.shopsphere.ecommerce.repository.UserRepository;
import com.shopsphere.ecommerce.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerShouldNormalizeEmailEncodePasswordAndAssignCustomerRole() {
        RegisterRequest request = new RegisterRequest();

        request.setFirstName("  Ada ");
        request.setLastName(" Lovelace  ");
        request.setEmail(" ADA@EXAMPLE.COM ");
        request.setPassword("StrongPassword123");

        when(userRepository.existsByEmailIgnoreCase("ada@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("StrongPassword123"))
                .thenReturn("encoded-password");

        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(7L);
                    return user;
                });

        UserResponse response = userService.register(request);

        assertEquals(7L, response.getId());
        assertEquals("Ada", response.getFirstName());
        assertEquals("Lovelace", response.getLastName());
        assertEquals("ada@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        assertEquals("encoded-password", captureSavedUser().getPassword());
    }

    @Test
    void registerShouldRejectAnExistingEmail() {
        RegisterRequest request = new RegisterRequest();

        request.setFirstName("Ada");
        request.setLastName("Lovelace");
        request.setEmail("ada@example.com");
        request.setPassword("StrongPassword123");

        when(userRepository.existsByEmailIgnoreCase("ada@example.com"))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> userService.register(request)
        );

        verify(userRepository, never()).saveAndFlush(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void loginShouldReturnJwtForValidCredentials() {
        User user = new User();

        user.setId(3L);
        user.setFirstName("Ada");
        user.setLastName("Lovelace");
        user.setEmail("ada@example.com");
        user.setPassword("encoded-password");
        user.setRole("CUSTOMER");
        user.setActive(true);

        LoginRequest request = new LoginRequest();

        request.setEmail(" ADA@EXAMPLE.COM ");
        request.setPassword("correct-password");

        when(userRepository.findByEmailIgnoreCase("ada@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "correct-password",
                "encoded-password"
        )).thenReturn(true);

        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        var response = userService.login(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals("ada@example.com", response.getUser().getEmail());
    }

    @Test
    void loginShouldRejectInvalidPassword() {
        User user = new User();

        user.setEmail("ada@example.com");
        user.setPassword("encoded-password");
        user.setActive(true);

        LoginRequest request = new LoginRequest();

        request.setEmail("ada@example.com");
        request.setPassword("wrong-password");

        when(userRepository.findByEmailIgnoreCase("ada@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrong-password",
                "encoded-password"
        )).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.login(request)
        );

        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void loginShouldRejectInactiveUser() {
        User user = new User();

        user.setEmail("ada@example.com");
        user.setPassword("encoded-password");
        user.setActive(false);

        LoginRequest request = new LoginRequest();

        request.setEmail("ada@example.com");
        request.setPassword("correct-password");

        when(userRepository.findByEmailIgnoreCase("ada@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.login(request)
        );

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(jwtService);
    }

    private User captureSavedUser() {
        var captor =
                org.mockito.ArgumentCaptor.forClass(User.class);

        verify(userRepository).saveAndFlush(captor.capture());

        return captor.getValue();
    }
}
