package com.dramatime.backend.favorite;

import com.dramatime.backend.favorite.dto.FavoriteResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public List<FavoriteResponse> getFavorites(
            Authentication authentication
    ) {
        UUID userId = favoriteService.getUserIdByUsername(
                authentication.getName()
        );

        return favoriteService.getUserFavorites(userId);
    }

    @PostMapping("/{productionId}")
    @ResponseStatus(HttpStatus.CREATED)
    public FavoriteResponse addFavorite(
            Authentication authentication,
            @PathVariable UUID productionId
    ) {
        UUID userId = favoriteService.getUserIdByUsername(
                authentication.getName()
        );

        return favoriteService.addFavorite(userId, productionId);
    }

    @DeleteMapping("/{productionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(
            Authentication authentication,
            @PathVariable UUID productionId
    ) {
        UUID userId = favoriteService.getUserIdByUsername(
                authentication.getName()
        );

        favoriteService.removeFavorite(userId, productionId);
    }
}