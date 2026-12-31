package com.dramatime.backend.favorite;

import com.dramatime.backend.favorite.dto.FavoriteResponse;
import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ProductionRepository productionRepository;
    private final FavoriteMapper favoriteMapper;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            UserRepository userRepository,
            ProductionRepository productionRepository,
            FavoriteMapper favoriteMapper
    ) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.productionRepository = productionRepository;
        this.favoriteMapper = favoriteMapper;
    }

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getUserFavorites(UUID userId) {
        return favoriteRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(favoriteMapper::toResponse)
                .toList();
    }

    @Transactional
    public FavoriteResponse addFavorite(UUID userId, UUID productionId) {
        if (favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)) {
            throw new IllegalArgumentException("Production is already in favorites");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new IllegalArgumentException("Production not found"));

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setProduction(production);

        Favorite savedFavorite = favoriteRepository.save(favorite);

        return favoriteMapper.toResponse(savedFavorite);
    }

    @Transactional
    public void removeFavorite(UUID userId, UUID productionId) {
        if (!favoriteRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)) {
            throw new IllegalArgumentException("Favorite not found");
        }

        favoriteRepository.deleteByUser_IdAndProduction_Id(
                userId, productionId);
    }

    @Transactional(readOnly = true)
    public UUID getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"))
                .getId();
    }
}