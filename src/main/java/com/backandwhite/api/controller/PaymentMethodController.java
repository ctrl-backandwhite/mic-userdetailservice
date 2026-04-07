package com.backandwhite.api.controller;

import com.backandwhite.api.dto.in.UserPaymentMethodDtoIn;
import com.backandwhite.api.dto.out.UserPaymentMethodDtoOut;
import com.backandwhite.api.mapper.PaymentMethodApiMapper;
import com.backandwhite.application.usecase.PaymentMethodUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.common.security.annotation.NxUser;
import com.backandwhite.domain.model.UserPaymentMethod;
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
@RequestMapping("/api/v1/payment-methods")
@RequiredArgsConstructor
public class PaymentMethodController {

        private final PaymentMethodUseCase paymentMethodUseCase;
        private final PaymentMethodApiMapper mapper;

        @GetMapping
        public ResponseEntity<List<UserPaymentMethodDtoOut>> getMyPaymentMethods(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId) {
                List<UserPaymentMethod> methods = paymentMethodUseCase.getByUserId(userId);
                List<UserPaymentMethodDtoOut> dtos = methods.stream().map(mapper::toDto).toList();
                return ResponseEntity.ok(dtos);
        }

        @PostMapping
        public ResponseEntity<UserPaymentMethodDtoOut> createPaymentMethod(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @Valid @RequestBody UserPaymentMethodDtoIn dtoIn) {
                UserPaymentMethod domain = mapper.toDomain(dtoIn);
                UserPaymentMethod created = paymentMethodUseCase.create(userId, domain);
                return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(created));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deletePaymentMethod(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String id) {
                paymentMethodUseCase.delete(userId, id);
                return ResponseEntity.noContent().build();
        }

        @PutMapping("/{id}")
        public ResponseEntity<UserPaymentMethodDtoOut> updatePaymentMethod(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String id,
                        @Valid @RequestBody UserPaymentMethodDtoIn dtoIn) {
                UserPaymentMethod domain = mapper.toDomain(dtoIn);
                UserPaymentMethod updated = paymentMethodUseCase.update(userId, id, domain);
                return ResponseEntity.ok(mapper.toDto(updated));
        }

        @PatchMapping("/{id}/default")
        public ResponseEntity<UserPaymentMethodDtoOut> setDefault(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String id) {
                UserPaymentMethod updated = paymentMethodUseCase.setDefault(userId, id);
                return ResponseEntity.ok(mapper.toDto(updated));
        }
}
