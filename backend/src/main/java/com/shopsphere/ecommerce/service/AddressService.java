package com.shopsphere.ecommerce.service;

import com.shopsphere.ecommerce.dto.request.AddressRequest;
import com.shopsphere.ecommerce.dto.response.AddressResponse;
import com.shopsphere.ecommerce.entity.Address;
import com.shopsphere.ecommerce.entity.User;
import com.shopsphere.ecommerce.exception.ResourceNotFoundException;
import com.shopsphere.ecommerce.repository.AddressRepository;
import com.shopsphere.ecommerce.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(
        AddressRepository addressRepository,
        UserRepository userRepository
    ) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(String email) {
        User user = getUser(email);

        return addressRepository
            .findByUserIdOrderByDefaultAddressDescCreatedAtDesc(user.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(String email, Long addressId) {
        User user = getUser(email);
        Address address = findOwnedAddress(user.getId(), addressId);

        return toResponse(address);
    }

    public AddressResponse createAddress(
        String email,
        AddressRequest request
    ) {
        User user = getUser(email);

        Address address = new Address();
        address.setUser(user);

        applyRequest(address, request);

        boolean isFirstAddress = !addressRepository.existsByUserId(user.getId());

        if (request.isDefaultAddress() || isFirstAddress) {
            clearDefaultAddress(user.getId());
            address.setDefaultAddress(true);
        } else {
            address.setDefaultAddress(false);
        }

        return toResponse(addressRepository.save(address));
    }

    public AddressResponse updateAddress(
        String email,
        Long addressId,
        AddressRequest request
    ) {
        User user = getUser(email);
        Address address = findOwnedAddress(user.getId(), addressId);

        applyRequest(address, request);

        if (request.isDefaultAddress()) {
            clearDefaultAddress(user.getId());
            address.setDefaultAddress(true);
        } else {
            address.setDefaultAddress(false);
        }

        return toResponse(addressRepository.save(address));
    }

    public AddressResponse setDefaultAddress(String email, Long addressId) {
        User user = getUser(email);
        Address address = findOwnedAddress(user.getId(), addressId);

        clearDefaultAddress(user.getId());
        address.setDefaultAddress(true);

        return toResponse(addressRepository.save(address));
    }

    public void deleteAddress(String email, Long addressId) {
        User user = getUser(email);
        Address address = findOwnedAddress(user.getId(), addressId);

        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);

        if (wasDefault) {
            List<Address> remainingAddresses =
                addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(
                    user.getId()
                );

            if (!remainingAddresses.isEmpty()) {
                Address newDefault = remainingAddresses.get(0);
                newDefault.setDefaultAddress(true);
                addressRepository.save(newDefault);
            }
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException(
                "User not found: " + email
            ));
    }

    private Address findOwnedAddress(Long userId, Long addressId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Address not found with id: " + addressId
            ));
    }

    private void clearDefaultAddress(Long userId) {
        List<Address> addresses =
            addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(
                userId
            );

        for (Address existingAddress : addresses) {
            if (existingAddress.isDefaultAddress()) {
                existingAddress.setDefaultAddress(false);
            }
        }

        addressRepository.saveAll(addresses);
    }

    private void applyRequest(Address address, AddressRequest request) {
        address.setRecipientName(request.getRecipientName().trim());
        address.setPhone(request.getPhone().trim());
        address.setAddressLine1(request.getAddressLine1().trim());

        address.setAddressLine2(
            request.getAddressLine2() == null
                ? null
                : request.getAddressLine2().trim()
        );

        address.setCity(request.getCity().trim());
        address.setState(request.getState().trim());
        address.setPostalCode(request.getPostalCode().trim());
        address.setCountry(request.getCountry().trim());
    }

    private AddressResponse toResponse(Address address) {
        return new AddressResponse(
            address.getId(),
            address.getRecipientName(),
            address.getPhone(),
            address.getAddressLine1(),
            address.getAddressLine2(),
            address.getCity(),
            address.getState(),
            address.getPostalCode(),
            address.getCountry(),
            address.isDefaultAddress(),
            address.getCreatedAt(),
            address.getUpdatedAt()
        );
    }
}