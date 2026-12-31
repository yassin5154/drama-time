package com.dramatime.backend.watchlist;

import com.dramatime.backend.watchlist.dto.WatchlistResponse;
import org.springframework.stereotype.Component;

@Component
public class WatchlistMapper {

    public WatchlistResponse toResponse(Watchlist watchlist) {
        return new WatchlistResponse(
                watchlist.getId(),
                watchlist.getProduction().getId(),
                watchlist.getProduction().getOriginalTitle(),
                watchlist.getCreatedAt()
        );
    }
}