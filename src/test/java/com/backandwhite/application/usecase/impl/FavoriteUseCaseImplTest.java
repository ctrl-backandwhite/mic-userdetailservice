package com.backandwhite.application.usecase.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.common.domain.model.PageResult;
import com.backandwhite.domain.model.UserFavorite;
import com.backandwhite.domain.repository.FavoriteRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FavoriteUseCaseImplTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @InjectMocks
    private FavoriteUseCaseImpl useCase;

    @Test
    void getByUserId_delegatesToRepository() {
        PageResult<UserFavorite> expected = new PageResult<>(List.of(), 0, 0, 0, 20, false, false);
        when(favoriteRepository.findByUserId("u1", 0, 20, "createdAt", false)).thenReturn(expected);

        PageResult<UserFavorite> result = useCase.getByUserId("u1", 0, 20, "createdAt", false);

        assertThat(result).isSameAs(expected);
    }

    @Test
    void add_whenExists_returnsExisting() {
        UserFavorite existing = UserFavorite.builder().id("f1").userId("u1").productId("p1").build();
        when(favoriteRepository.findByUserIdAndProductId("u1", "p1")).thenReturn(Optional.of(existing));

        UserFavorite result = useCase.add("u1", "p1");

        assertThat(result).isSameAs(existing);
        verify(favoriteRepository, never()).save(any());
    }

    @Test
    void add_whenNotExists_savesNewFavorite() {
        when(favoriteRepository.findByUserIdAndProductId("u1", "p1")).thenReturn(Optional.empty());
        when(favoriteRepository.save(any(UserFavorite.class))).thenAnswer(inv -> inv.getArgument(0));

        UserFavorite result = useCase.add("u1", "p1");

        assertThat(result.getUserId()).isEqualTo("u1");
        assertThat(result.getProductId()).isEqualTo("p1");
    }

    @Test
    void remove_callsRepository() {
        useCase.remove("u1", "p1");

        verify(favoriteRepository).deleteByUserIdAndProductId("u1", "p1");
    }

    @Test
    void isFavorite_delegatesToRepository() {
        when(favoriteRepository.existsByUserIdAndProductId("u1", "p1")).thenReturn(true);

        assertThat(useCase.isFavorite("u1", "p1")).isTrue();
    }
}
