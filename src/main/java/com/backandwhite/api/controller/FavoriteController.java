package com.backandwhite.api.controller;

import com.backandwhite.api.dto.PaginationDtoOut;
import com.backandwhite.api.dto.out.FavoriteDtoOut;
import com.backandwhite.api.mapper.FavoriteApiMapper;
import com.backandwhite.api.util.PageableUtils;
import com.backandwhite.application.usecase.FavoriteUseCase;
import com.backandwhite.common.constants.AppConstants;
import com.backandwhite.common.security.annotation.NxUser;
import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserFavorite;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
public class FavoriteController {

        private final FavoriteUseCase favoriteUseCase;
        private final FavoriteApiMapper mapper;

        @GetMapping
        public ResponseEntity<PaginationDtoOut<FavoriteDtoOut>> getMyFavorites(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(defaultValue = "createdAt") String sortBy,
                        @RequestParam(defaultValue = "false") boolean ascending) {
                PageResult<UserFavorite> favorites = favoriteUseCase.getByUserId(userId, page, size, sortBy, ascending);
                return ResponseEntity.ok(PageableUtils.toResponse(favorites, mapper::toDto));
        }

        @PostMapping("/{productId}")
        public ResponseEntity<FavoriteDtoOut> addFavorite(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String productId) {
                UserFavorite favorite = favoriteUseCase.add(userId, productId);
                return ResponseEntity.ok(mapper.toDto(favorite));
        }

        @DeleteMapping("/{productId}")
        public ResponseEntity<Void> removeFavorite(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String productId) {
                favoriteUseCase.remove(userId, productId);
                return ResponseEntity.noContent().build();
        }

        @GetMapping("/check/{productId}")
        public ResponseEntity<Map<String, Boolean>> isFavorite(
                        @RequestHeader(AppConstants.HEADER_NX036_AUTH) String nxAuth,
                        @RequestHeader(AppConstants.HEADER_AUTH_EMAIL) String userId,
                        @PathVariable String productId) {
                boolean result = favoriteUseCase.isFavorite(userId, productId);
                return ResponseEntity.ok(Map.of("isFavorite", result));
        }
}
