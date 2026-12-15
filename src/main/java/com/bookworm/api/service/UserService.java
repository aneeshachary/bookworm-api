package com.bookworm.api.service;

import com.bookworm.api.dto.AddressDto;
import com.bookworm.api.dto.AddressRequest;
import com.bookworm.api.entity.Address;
import com.bookworm.api.entity.User;
import com.bookworm.api.exception.ResourceNotFoundException;
import com.bookworm.api.repository.AddressRepository;
import com.bookworm.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public List<AddressDto> listAddresses(String userId) {
        return addressRepository.findByUserId(userId).stream().map(this::toDto).toList();
    }

    @Transactional
    public AddressDto addAddress(String userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Address address = Address.builder()
                .user(user).firstName(request.firstName()).lastName(request.lastName())
                .addressLine1(request.addressLine1()).addressLine2(request.addressLine2())
                .city(request.city()).pin(request.pin()).state(request.state())
                .country(request.country()).email(request.email()).phone(request.phone())
                .isDefault(false).build();
        return toDto(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(String userId, String addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + addressId));
        if (!address.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Address not found: " + addressId);
        }
        addressRepository.delete(address);
    }

    private AddressDto toDto(Address a) {
        return new AddressDto(a.getId(), a.getFirstName(), a.getLastName(),
                a.getAddressLine1(), a.getAddressLine2(), a.getCity(), a.getPin(),
                a.getState(), a.getCountry(), a.getEmail(), a.getPhone(),
                Boolean.TRUE.equals(a.getIsDefault()));
    }
}
