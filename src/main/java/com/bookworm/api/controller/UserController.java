package com.bookworm.api.controller;

import com.bookworm.api.dto.AddressDto;
import com.bookworm.api.dto.AddressRequest;
import com.bookworm.api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/users/me/addresses")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<AddressDto>> listAddresses(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.listAddresses(userDetails.getUsername()));
    }

    @PostMapping
    public ResponseEntity<AddressDto> addAddress(
            @Valid @RequestBody AddressRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.addAddress(userDetails.getUsername(), request));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable String addressId,
            @AuthenticationPrincipal UserDetails userDetails) {
        userService.deleteAddress(userDetails.getUsername(), addressId);
        return ResponseEntity.noContent().build();
    }
}
