package com.dramatime.backend.favorite;

import com.dramatime.backend.favorite.dto.FavoriteResponse;
import org.springframework.stereotype.Component;

@Component
public class FavoriteMapper {

    public FavoriteResponse toResponse(Favorite favorite) {
        return new FavoriteResponse(
                favorite.getId(),
                favorite.getProduction().getId(),
                favorite.getProduction().getOriginalTitle(),
                favorite.getCreatedAt()
        );
    }
}