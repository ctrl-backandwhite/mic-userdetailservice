package com.backandwhite.api.controller;

import com.backandwhite.api.dto.in.SyncIdentityDtoIn;
import com.backandwhite.api.dto.in.UserProfileDtoIn;
import com.backandwhite.api.dto.out.UserProfileDtoOut;
import com.backandwhite.api.mapper.ProfileApiMapper;
import com.backandwhite.application.usecase.ProfileUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.common.security.annotation.NxUser;
import com.backandwhite.domain.model.UserProfile;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

        private final ProfileUseCase profileUseCase;
        private final ProfileApiMapper mapper;

        @GetMapping("/me")
        public ResponseEntity<UserProfileDtoOut> getMyProfile(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId) {
                UserProfile profile = profileUseCase.getOrCreate(userId);
                return ResponseEntity.ok(mapper.toDto(profile));
        }

        @PutMapping("/me")
        public ResponseEntity<UserProfileDtoOut> updateMyProfile(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @Valid @RequestBody UserProfileDtoIn dtoIn) {
                UserProfile domain = mapper.toDomain(dtoIn);
                UserProfile updated = profileUseCase.update(userId, domain);
                return ResponseEntity.ok(mapper.toDto(updated));
        }

        @PutMapping("/me/avatar")
        public ResponseEntity<UserProfileDtoOut> updateAvatar(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @RequestBody String avatarUrl) {
                UserProfile updated = profileUseCase.updateAvatar(userId, avatarUrl);
                return ResponseEntity.ok(mapper.toDto(updated));
        }

        @PutMapping("/me/sync")
        public ResponseEntity<UserProfileDtoOut> syncIdentity(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @Valid @RequestBody SyncIdentityDtoIn dtoIn) {
                UserProfile updated = profileUseCase.syncIdentity(userId, dtoIn.getFirstName(), dtoIn.getLastName(),
                                dtoIn.getNickName(), dtoIn.getEmail());
                return ResponseEntity.ok(mapper.toDto(updated));
        }
}
