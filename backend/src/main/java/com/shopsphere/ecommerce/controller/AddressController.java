package com.shopsphere.ecommerce.controller;

import com.shopsphere.ecommerce.dto.request.AddressRequest;
import com.shopsphere.ecommerce.dto.response.AddressResponse;
import com.shopsphere.ecommerce.service.AddressService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAddresses(
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            addressService.getAddresses(authentication.getName())
        );
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddress(
        Authentication authentication,
        @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(
            addressService.getAddress(authentication.getName(), addressId)
        );
    }

    @PostMapping
    public ResponseEntity<AddressResponse> createAddress(
        Authentication authentication,
        @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(
                addressService.createAddress(
                    authentication.getName(),
                    request
                )
            );
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
        Authentication authentication,
        @PathVariable Long addressId,
        @Valid @RequestBody AddressRequest request
    ) {
        return ResponseEntity.ok(
            addressService.updateAddress(
                authentication.getName(),
                addressId,
                request
            )
        );
    }

    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
        Authentication authentication,
        @PathVariable Long addressId
    ) {
        return ResponseEntity.ok(
            addressService.setDefaultAddress(
                authentication.getName(),
                addressId
            )
        );
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
        Authentication authentication,
        @PathVariable Long addressId
    ) {
        addressService.deleteAddress(
            authentication.getName(),
            addressId
        );

        return ResponseEntity.noContent().build();
    }
}