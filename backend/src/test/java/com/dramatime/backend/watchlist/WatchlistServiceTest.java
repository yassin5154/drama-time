package com.dramatime.backend.watchlist;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import com.dramatime.backend.watchlist.dto.WatchlistResponse;

@ExtendWith(MockitoExtension.class)
class WatchlistServiceTest {

    @Mock
    private WatchlistRepository watchlistRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductionRepository productionRepository;

    @Mock
    private WatchlistMapper watchlistMapper;

    @InjectMocks
    private WatchlistService watchlistService;

    @Test
    void getUserWatchlist_shouldReturnUserWatchlist() {
        UUID userId = UUID.randomUUID();

        Watchlist first = mock(Watchlist.class);
        Watchlist second = mock(Watchlist.class);

        WatchlistResponse firstResponse = new WatchlistResponse(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Series One",
                java.time.OffsetDateTime.now()
        );

        WatchlistResponse secondResponse = new WatchlistResponse(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Series Two",
                java.time.OffsetDateTime.now()
        );

        when(watchlistRepository.findByUser_IdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(first, second));

        when(watchlistMapper.toResponse(first)).thenReturn(firstResponse);
        when(watchlistMapper.toResponse(second)).thenReturn(secondResponse);

        List<WatchlistResponse> result =
                watchlistService.getUserWatchlist(userId);

        assertEquals(2, result.size());
        assertEquals("Series One", result.get(0).productionTitle());
        assertEquals("Series Two", result.get(1).productionTitle());

        verify(watchlistMapper).toResponse(first);
        verify(watchlistMapper).toResponse(second);
    }

    @Test
    void addToWatchlist_shouldSaveWatchlistEntry() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        WatchlistResponse response = new WatchlistResponse(
                UUID.randomUUID(),
                productionId,
                "Test Series",
                java.time.OffsetDateTime.now()
        );

        when(watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(watchlistRepository.save(any(Watchlist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(watchlistMapper.toResponse(any(Watchlist.class)))
                .thenReturn(response);

        WatchlistResponse result =
                watchlistService.addToWatchlist(userId, productionId);

        assertNotNull(result);
        assertEquals(productionId, result.productionId());
        assertEquals("Test Series", result.productionTitle());

        verify(watchlistRepository).save(any(Watchlist.class));
        verify(watchlistMapper).toResponse(any(Watchlist.class));
    }

    @Test
    void addToWatchlist_shouldThrowExceptionWhenAlreadyExists() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> watchlistService.addToWatchlist(userId, productionId)
        );

        assertEquals(
                "Production is already in the watchlist",
                exception.getMessage()
        );

        verify(userRepository, never()).findById(any());
        verify(productionRepository, never()).findById(any());
        verify(watchlistRepository, never()).save(any());
    }

    @Test
    void addToWatchlist_shouldThrowExceptionWhenUserNotFound() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> watchlistService.addToWatchlist(userId, productionId)
        );

        assertEquals("User not found", exception.getMessage());

        verify(productionRepository, never()).findById(any());
        verify(watchlistRepository, never()).save(any());
    }

    @Test
    void addToWatchlist_shouldThrowExceptionWhenProductionNotFound() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);

        when(watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> watchlistService.addToWatchlist(userId, productionId)
        );

        assertEquals("Production not found", exception.getMessage());

        verify(watchlistRepository, never()).save(any());
    }

    @Test
    void removeFromWatchlist_shouldDeleteEntry() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(true);

        watchlistService.removeFromWatchlist(userId, productionId);

        verify(watchlistRepository)
                .deleteByUser_IdAndProduction_Id(userId, productionId);
    }

    @Test
    void removeFromWatchlist_shouldThrowExceptionWhenEntryDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> watchlistService.removeFromWatchlist(userId, productionId)
        );

        assertEquals(
                "Production is not in the watchlist",
                exception.getMessage()
        );

        verify(watchlistRepository, never())
                .deleteByUser_IdAndProduction_Id(any(), any());
    }

}