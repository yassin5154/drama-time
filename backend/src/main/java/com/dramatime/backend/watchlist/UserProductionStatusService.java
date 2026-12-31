package com.dramatime.backend.watchlist;

import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.user.UserRepository;
import com.dramatime.backend.watchlist.dto.UserProductionStatusResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import java.util.Optional;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.user.User;

import java.time.OffsetDateTime;

import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProductionStatusService {

    private final UserProductionStatusRepository userProductionStatusRepository;
    private final UserRepository userRepository;
    private final ProductionRepository productionRepository;
    private final UserProductionStatusMapper userProductionStatusMapper;

    public UserProductionStatusService(
            UserProductionStatusRepository userProductionStatusRepository,
            UserRepository userRepository,
            ProductionRepository productionRepository,
            UserProductionStatusMapper userProductionStatusMapper
    ) {
        this.userProductionStatusRepository = userProductionStatusRepository;
        this.userRepository = userRepository;
        this.productionRepository = productionRepository;
        this.userProductionStatusMapper = userProductionStatusMapper;
    }

    @Transactional(readOnly = true)
    public List<UserProductionStatusResponse> getUserStatuses(UUID userId) {
        return userProductionStatusRepository
                .findByUser_IdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(userProductionStatusMapper::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public Optional<UserProductionStatusResponse> getUserStatus(
            UUID userId,
            UUID productionId
    ) {
        return userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId)
                .map(userProductionStatusMapper::toResponse);
    }

    @Transactional
    public UserProductionStatusResponse updateStatus(
            UUID userId,
            UUID productionId,
            WatchStatus status
    ) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new IllegalArgumentException("Production not found"));

        UserProductionStatus userStatus = userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId)
                .orElseGet(UserProductionStatus::new);

        userStatus.setUser(user);
        userStatus.setProduction(production);
        userStatus.setStatus(status);

        if (status == WatchStatus.PLAN_TO_WATCH) {
            userStatus.setStartedAt(null);
            userStatus.setCompletedAt(null);
        } else if (status == WatchStatus.WATCHING) {
            if (userStatus.getStartedAt() == null) {
                userStatus.setStartedAt(OffsetDateTime.now());
            }
            userStatus.setCompletedAt(null);
        } else if (status == WatchStatus.COMPLETED) {
            if (userStatus.getStartedAt() == null) {
                userStatus.setStartedAt(OffsetDateTime.now());
            }
            userStatus.setCompletedAt(OffsetDateTime.now());
        } else if (status == WatchStatus.DROPPED) {
            userStatus.setCompletedAt(null);
        }

        UserProductionStatus savedStatus =
                userProductionStatusRepository.save(userStatus);

        return userProductionStatusMapper.toResponse(savedStatus);
    }
}