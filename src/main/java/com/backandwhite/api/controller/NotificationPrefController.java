package com.backandwhite.api.controller;

import com.backandwhite.api.dto.in.NotificationPrefDtoIn;
import com.backandwhite.api.dto.out.NotificationPrefDtoOut;
import com.backandwhite.api.mapper.NotificationPrefApiMapper;
import com.backandwhite.application.usecase.NotificationPrefUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.common.security.annotation.NxUser;
import com.backandwhite.domain.model.UserNotificationPref;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notification-prefs")
@RequiredArgsConstructor
public class NotificationPrefController {

        private final NotificationPrefUseCase notificationPrefUseCase;
        private final NotificationPrefApiMapper mapper;

        @GetMapping
        public ResponseEntity<NotificationPrefDtoOut> getMyPreferences(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId) {
                UserNotificationPref pref = notificationPrefUseCase.getOrCreate(userId);
                return ResponseEntity.ok(mapper.toDto(pref));
        }

        @PutMapping
        public ResponseEntity<NotificationPrefDtoOut> updateMyPreferences(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @Valid @RequestBody NotificationPrefDtoIn dtoIn) {
                UserNotificationPref domain = mapper.toDomain(dtoIn);
                UserNotificationPref updated = notificationPrefUseCase.update(userId, domain);
                return ResponseEntity.ok(mapper.toDto(updated));
        }
}
