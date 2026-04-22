package com.backandwhite.api.controller;

import com.backandwhite.api.dto.in.NotificationPrefDtoIn;
import com.backandwhite.api.dto.out.NotificationPrefDtoOut;
import com.backandwhite.api.mapper.NotificationPrefApiMapper;
import com.backandwhite.application.usecase.NotificationPrefUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.common.security.annotation.NxInternal;
import com.backandwhite.common.security.annotation.NxUser;
import com.backandwhite.domain.model.UserNotificationPref;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    @NxUser
    public ResponseEntity<NotificationPrefDtoOut> getMyPreferences(
            @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
            @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId) {
        UserNotificationPref pref = notificationPrefUseCase.getOrCreate(userId);
        return ResponseEntity.ok(mapper.toDto(pref));
    }

    @PutMapping
    @NxUser
    public ResponseEntity<NotificationPrefDtoOut> updateMyPreferences(
            @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
            @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
            @Valid @RequestBody NotificationPrefDtoIn dtoIn) {
        UserNotificationPref domain = mapper.toDomain(dtoIn);
        UserNotificationPref updated = notificationPrefUseCase.update(userId, domain);
        return ResponseEntity.ok(mapper.toDto(updated));
    }

    /**
     * Service-to-service lookup used by mic-notificationservice before it
     * dispatches marketing emails to a given recipient. Requires
     * {@code X-nx036-auth} header (gateway-only) so external callers can't
     * enumerate the table.
     */
    @GetMapping("/by-email/{email}")
    @NxInternal
    public ResponseEntity<NotificationPrefDtoOut> lookupByEmail(
            @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth, @PathVariable String email) {
        UserNotificationPref pref = notificationPrefUseCase.getOrCreate(email);
        return ResponseEntity.ok(mapper.toDto(pref));
    }
}
