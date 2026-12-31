package com.dramatime.backend.watchlist;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.watchlist.dto.UserProductionStatusResponse;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserProductionStatusMapperTest {

    private final UserProductionStatusMapper mapper =
            new UserProductionStatusMapper();

    @Test
    void toResponseShouldMapAllFields() {
        UUID statusId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        OffsetDateTime startedAt = OffsetDateTime.now().minusDays(5);
        OffsetDateTime completedAt = OffsetDateTime.now();
        OffsetDateTime updatedAt = OffsetDateTime.now();

        Production production = mock(Production.class);

        when(production.getId()).thenReturn(productionId);
        when(production.getOriginalTitle()).thenReturn("Drama Time Test");

        UserProductionStatus userStatus = mock(UserProductionStatus.class);

        when(userStatus.getId()).thenReturn(statusId);
        when(userStatus.getProduction()).thenReturn(production);
        when(userStatus.getStatus()).thenReturn(WatchStatus.COMPLETED);
        when(userStatus.getStartedAt()).thenReturn(startedAt);
        when(userStatus.getCompletedAt()).thenReturn(completedAt);
        when(userStatus.getUpdatedAt()).thenReturn(updatedAt);

        UserProductionStatusResponse result = mapper.toResponse(userStatus);

        assertEquals(statusId, result.id());
        assertEquals(productionId, result.productionId());
        assertEquals("Drama Time Test", result.productionTitle());
        assertEquals(WatchStatus.COMPLETED, result.status());
        assertEquals(startedAt, result.startedAt());
        assertEquals(completedAt, result.completedAt());
        assertEquals(updatedAt, result.updatedAt());
    }
}