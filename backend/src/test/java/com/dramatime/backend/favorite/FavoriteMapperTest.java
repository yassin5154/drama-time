package com.dramatime.backend.favorite;

import com.dramatime.backend.favorite.dto.FavoriteResponse;
import com.dramatime.backend.production.Production;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FavoriteMapperTest {

    @Test
    void toResponseShouldMapFavoriteCorrectly() {
        UUID favoriteId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();
        OffsetDateTime addedAt = OffsetDateTime.now();

        Favorite favorite = mock(Favorite.class);
        Production production = mock(Production.class);

        when(favorite.getId()).thenReturn(favoriteId);
        when(favorite.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);
        when(production.getOriginalTitle()).thenReturn("Drama Time Test");
        when(favorite.getCreatedAt()).thenReturn(addedAt);

        FavoriteMapper mapper = new FavoriteMapper();

        FavoriteResponse response = mapper.toResponse(favorite);

        assertEquals(favoriteId, response.id());
        assertEquals(productionId, response.productionId());
        assertEquals("Drama Time Test", response.productionTitle());
        assertEquals(addedAt, response.addedAt());
    }
}