package com.dramatime.backend.favorite;

import com.dramatime.backend.favorite.dto.FavoriteResponse;
import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductionRepository productionRepository;

    @Mock
    private FavoriteMapper favoriteMapper;

    @InjectMocks
    private FavoriteService favoriteService;

    @Test
    void getUserFavoritesShouldReturnUserFavorites() {
        UUID userId = UUID.randomUUID();

        Favorite favorite1 = mock(Favorite.class);
        Favorite favorite2 = mock(Favorite.class);

        FavoriteResponse response1 = mock(FavoriteResponse.class);
        FavoriteResponse response2 = mock(FavoriteResponse.class);

        when(favoriteRepository.findByUser_IdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(favorite1, favorite2));

        when(favoriteMapper.toResponse(favorite1)).thenReturn(response1);
        when(favoriteMapper.toResponse(favorite2)).thenReturn(response2);

        List<FavoriteResponse> result =
                favoriteService.getUserFavorites(userId);

        assertEquals(2, result.size());
        assertSame(response1, result.get(0));
        assertSame(response2, result.get(1));

        verify(favoriteMapper).toResponse(favorite1);
        verify(favoriteMapper).toResponse(favorite2);
    }

    @Test
    void addFavoriteShouldCreateFavoriteSuccessfully() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);
        FavoriteResponse response = mock(FavoriteResponse.class);

        when(favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(favoriteRepository.save(any(Favorite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(favoriteMapper.toResponse(any(Favorite.class)))
                .thenReturn(response);

        FavoriteResponse result =
                favoriteService.addFavorite(userId, productionId);

        assertSame(response, result);

        verify(favoriteRepository).save(any(Favorite.class));
        verify(favoriteMapper).toResponse(any(Favorite.class));
    }

    @Test
    void addFavoriteShouldThrowExceptionWhenFavoriteAlreadyExists() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> favoriteService.addFavorite(userId, productionId)
        );

        assertEquals("Production is already in favorites", exception.getMessage());

        verify(favoriteRepository, never()).save(any(Favorite.class));
        verifyNoInteractions(userRepository, productionRepository, favoriteMapper);
    }

    @Test
    void addFavoriteShouldThrowExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> favoriteService.addFavorite(userId, productionId)
        );

        assertEquals("User not found", exception.getMessage());

        verify(favoriteRepository, never()).save(any(Favorite.class));
        verifyNoInteractions(productionRepository, favoriteMapper);
    }

    @Test
    void addFavoriteShouldThrowExceptionWhenProductionDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);

        when(favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> favoriteService.addFavorite(userId, productionId)
        );

        assertEquals("Production not found", exception.getMessage());

        verify(favoriteRepository, never()).save(any(Favorite.class));
        verifyNoInteractions(favoriteMapper);
    }

    @Test
    void removeFavoriteShouldDeleteExistingFavorite() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(true);

        favoriteService.removeFavorite(userId, productionId);

        verify(favoriteRepository)
                .deleteByUser_IdAndProduction_Id(userId, productionId);
    }

    @Test
    void removeFavoriteShouldThrowExceptionWhenFavoriteDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> favoriteService.removeFavorite(userId, productionId)
        );

        assertEquals("Favorite not found", exception.getMessage());

        verify(favoriteRepository, never())
                .deleteByUser_IdAndProduction_Id(any(), any());
    }

    @Test
    void getUserIdByUsernameShouldReturnUserId() {
        String username = "testuser";
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));
        when(user.getId()).thenReturn(userId);

        UUID result = favoriteService.getUserIdByUsername(username);

        assertEquals(userId, result);
    }

    @Test
    void getUserIdByUsernameShouldThrowExceptionWhenUserDoesNotExist() {
        String username = "unknown";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> favoriteService.getUserIdByUsername(username)
        );

        assertEquals("User not found", exception.getMessage());
    }
}