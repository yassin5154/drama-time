package com.dramatime.backend.watchlist;

import com.dramatime.backend.watchlist.dto.UserProductionStatusResponse;
import org.springframework.stereotype.Component;

@Component
public class UserProductionStatusMapper {

    public UserProductionStatusResponse toResponse(
            UserProductionStatus userStatus
    ) {
        return new UserProductionStatusResponse(
                userStatus.getId(),
                userStatus.getProduction().getId(),
                userStatus.getProduction().getOriginalTitle(),
                userStatus.getStatus(),
                userStatus.getStartedAt(),
                userStatus.getCompletedAt(),
                userStatus.getUpdatedAt()
        );
    }
}