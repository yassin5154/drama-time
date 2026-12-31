package com.dramatime.backend.watchlist;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.watchlist.dto.WatchlistResponse;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WatchlistMapperTest {

    private final WatchlistMapper watchlistMapper = new WatchlistMapper();

    @Test
    void toResponse_shouldMapAllFields() {
        UUID watchlistId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now();

        Production production = mock(Production.class);
        Watchlist watchlist = mock(Watchlist.class);

        when(watchlist.getId()).thenReturn(watchlistId);
        when(watchlist.getProduction()).thenReturn(production);
        when(watchlist.getCreatedAt()).thenReturn(createdAt);
        when(production.getId()).thenReturn(productionId);
        when(production.getOriginalTitle()).thenReturn("Test Series");

        WatchlistResponse result = watchlistMapper.toResponse(watchlist);

        assertEquals(watchlistId, result.id());
        assertEquals(productionId, result.productionId());
        assertEquals("Test Series", result.productionTitle());
        assertEquals(createdAt, result.addedAt());
    }
}