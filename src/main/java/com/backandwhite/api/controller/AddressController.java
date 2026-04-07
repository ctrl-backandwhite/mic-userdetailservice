package com.backandwhite.api.controller;

import com.backandwhite.api.dto.in.UserAddressDtoIn;
import com.backandwhite.api.dto.out.UserAddressDtoOut;
import com.backandwhite.api.mapper.AddressApiMapper;
import com.backandwhite.application.usecase.AddressUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.common.security.annotation.NxUser;
import com.backandwhite.domain.model.UserAddress;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
public class AddressController {

        private final AddressUseCase addressUseCase;
        private final AddressApiMapper mapper;

        @GetMapping
        public ResponseEntity<List<UserAddressDtoOut>> getMyAddresses(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId) {
                List<UserAddress> addresses = addressUseCase.getByUserId(userId);
                List<UserAddressDtoOut> dtos = addresses.stream().map(mapper::toDto).toList();
                return ResponseEntity.ok(dtos);
        }

        @PostMapping
        public ResponseEntity<UserAddressDtoOut> createAddress(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @Valid @RequestBody UserAddressDtoIn dtoIn) {
                UserAddress domain = mapper.toDomain(dtoIn);
                UserAddress created = addressUseCase.create(userId, domain);
                return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(created));
        }

        @PutMapping("/{id}")
        public ResponseEntity<UserAddressDtoOut> updateAddress(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String id,
                        @Valid @RequestBody UserAddressDtoIn dtoIn) {
                UserAddress domain = mapper.toDomain(dtoIn);
                UserAddress updated = addressUseCase.update(userId, id, domain);
                return ResponseEntity.ok(mapper.toDto(updated));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteAddress(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String id) {
                addressUseCase.delete(userId, id);
                return ResponseEntity.noContent().build();
        }

        @PatchMapping("/{id}/default")
        public ResponseEntity<UserAddressDtoOut> setDefault(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String id) {
                UserAddress updated = addressUseCase.setDefault(userId, id);
                return ResponseEntity.ok(mapper.toDto(updated));
        }
}
