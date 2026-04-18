package com.backandwhite.api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.api.dto.PaginationDtoOut;
import com.backandwhite.api.dto.out.FavoriteDtoOut;
import com.backandwhite.api.mapper.FavoriteApiMapper;
import com.backandwhite.application.usecase.FavoriteUseCase;
import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserFavorite;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class FavoriteControllerTest {

    @Mock
    private FavoriteUseCase favoriteUseCase;

    @Mock
    private FavoriteApiMapper mapper;

    @InjectMocks
    private FavoriteController controller;

    @Test
    void getMyFavorites_returnsPagination() {
        UserFavorite fav = UserFavorite.builder().id("f1").build();
        FavoriteDtoOut dto = FavoriteDtoOut.builder().id("f1").build();
        PageResult<UserFavorite> pr = new PageResult<>(List.of(fav), 1, 1, 0, 20, false, false);
        when(favoriteUseCase.getByUserId("u1", 0, 20, "createdAt", false)).thenReturn(pr);
        when(mapper.toDto(fav)).thenReturn(dto);

        ResponseEntity<PaginationDtoOut<FavoriteDtoOut>> response = controller.getMyFavorites("tkn", "u1", 0, 20,
                "createdAt", false);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getContent()).containsExactly(dto);
    }

    @Test
    void addFavorite_returnsOk() {
        UserFavorite fav = UserFavorite.builder().id("f1").build();
        FavoriteDtoOut dto = FavoriteDtoOut.builder().id("f1").build();
        when(favoriteUseCase.add("u1", "p1")).thenReturn(fav);
        when(mapper.toDto(fav)).thenReturn(dto);

        ResponseEntity<FavoriteDtoOut> response = controller.addFavorite("tkn", "u1", "p1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
    }

    @Test
    void removeFavorite_returnsNoContent() {
        ResponseEntity<Void> response = controller.removeFavorite("tkn", "u1", "p1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(favoriteUseCase).remove("u1", "p1");
    }

    @Test
    void isFavorite_returnsMap() {
        when(favoriteUseCase.isFavorite("u1", "p1")).thenReturn(true);

        ResponseEntity<Map<String, Boolean>> response = controller.isFavorite("tkn", "u1", "p1");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("isFavorite", true);
    }
}
