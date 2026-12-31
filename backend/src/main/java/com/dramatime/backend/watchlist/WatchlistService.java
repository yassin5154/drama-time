
package com.dramatime.backend.watchlist;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import com.dramatime.backend.watchlist.dto.WatchlistResponse;
import java.util.stream.Collectors;

@Service
@Transactional
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final UserRepository userRepository;
    private final ProductionRepository productionRepository;
    private final WatchlistMapper watchlistMapper;

    public WatchlistService(
            WatchlistRepository watchlistRepository,
            UserRepository userRepository,
            ProductionRepository productionRepository,
            WatchlistMapper watchlistMapper) {

        this.watchlistRepository = watchlistRepository;
        this.userRepository = userRepository;
        this.productionRepository = productionRepository;
        this.watchlistMapper = watchlistMapper;
    }

    public List<WatchlistResponse> getUserWatchlist(UUID userId) {
        return watchlistRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(watchlistMapper::toResponse)
                .toList();
    }

    public WatchlistResponse addToWatchlist(UUID userId, UUID productionId) {

        if (watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)) {
            throw new IllegalArgumentException(
                    "Production is already in the watchlist"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"
                ));

        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Production not found"
                ));

        Watchlist watchlist = new Watchlist();
        watchlist.setUser(user);
        watchlist.setProduction(production);

        Watchlist savedWatchlist = watchlistRepository.save(watchlist);

        return watchlistMapper.toResponse(savedWatchlist);
    }

    public void removeFromWatchlist(UUID userId, UUID productionId) {

        if (!watchlistRepository.existsByUser_IdAndProduction_Id(
                userId, productionId)) {
            throw new IllegalArgumentException(
                    "Production is not in the watchlist"
            );
        }

        watchlistRepository.deleteByUser_IdAndProduction_Id(
                userId, productionId
        );
    }

    @Transactional(readOnly = true)
    public UUID getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"
                ))
                .getId();
    }
}
