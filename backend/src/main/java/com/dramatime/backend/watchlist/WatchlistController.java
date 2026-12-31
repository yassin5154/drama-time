package com.dramatime.backend.watchlist;

import com.dramatime.backend.watchlist.dto.WatchlistResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/v1/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @GetMapping
    public List<WatchlistResponse> getMyWatchlist(
            Authentication authentication) {

        UUID userId = watchlistService.getUserIdByUsername(
                authentication.getName()
        );

        return watchlistService.getUserWatchlist(userId);
    }

    @PostMapping("/{productionId}")
    @ResponseStatus(HttpStatus.CREATED)
    public WatchlistResponse addToMyWatchlist(
            Authentication authentication,
            @PathVariable UUID productionId) {

        UUID userId = watchlistService.getUserIdByUsername(
                authentication.getName()
        );

        return watchlistService.addToWatchlist(userId, productionId);
    }

    @DeleteMapping("/{productionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromMyWatchlist(
            Authentication authentication,
            @PathVariable UUID productionId) {

        UUID userId = watchlistService.getUserIdByUsername(
                authentication.getName()
        );

        watchlistService.removeFromWatchlist(userId, productionId);
    }
}