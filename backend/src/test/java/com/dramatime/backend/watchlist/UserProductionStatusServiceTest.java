package com.dramatime.backend.watchlist;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import java.time.OffsetDateTime;

import com.dramatime.backend.watchlist.dto.UserProductionStatusResponse;

@ExtendWith(MockitoExtension.class)
class UserProductionStatusServiceTest {

    @Mock
    private UserProductionStatusRepository userProductionStatusRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductionRepository productionRepository;

    @Mock
    private UserProductionStatusMapper userProductionStatusMapper;

    @InjectMocks
    private UserProductionStatusService userProductionStatusService;

    private UserProductionStatusResponse createResponse(
            UserProductionStatus status
    ) {
        return new UserProductionStatusResponse(
                UUID.randomUUID(),
                status.getProduction().getId(),
                "Drama Time Test",
                status.getStatus(),
                status.getStartedAt(),
                status.getCompletedAt(),
                OffsetDateTime.now()
        );
    }

    @Test
    void getUserStatusesShouldReturnUserStatuses() {
        UUID userId = UUID.randomUUID();

        UserProductionStatus status = new UserProductionStatus();

        UserProductionStatusResponse response =
                new UserProductionStatusResponse(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        "Drama Time Test",
                        WatchStatus.WATCHING,
                        null,
                        null,
                        OffsetDateTime.now()
                );

        when(userProductionStatusRepository
                .findByUser_IdOrderByUpdatedAtDesc(userId))
                .thenReturn(List.of(status));

        when(userProductionStatusMapper.toResponse(status))
                .thenReturn(response);

        List<UserProductionStatusResponse> result =
                userProductionStatusService.getUserStatuses(userId);

        assertEquals(1, result.size());
        assertSame(response, result.get(0));

        verify(userProductionStatusMapper).toResponse(status);
    }

    @Test
    void getUserStatusShouldReturnStatusWhenFound() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        UserProductionStatus status = new UserProductionStatus();

        UserProductionStatusResponse response =
                new UserProductionStatusResponse(
                        UUID.randomUUID(),
                        productionId,
                        "Drama Time Test",
                        WatchStatus.WATCHING,
                        null,
                        null,
                        OffsetDateTime.now()
                );

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.of(status));

        when(userProductionStatusMapper.toResponse(status))
                .thenReturn(response);

        Optional<UserProductionStatusResponse> result =
                userProductionStatusService.getUserStatus(userId, productionId);

        assertTrue(result.isPresent());
        assertSame(response, result.get());

        verify(userProductionStatusMapper).toResponse(status);
    }

    @Test
    void getUserStatusShouldReturnEmptyWhenNotFound() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.empty());

        Optional<UserProductionStatusResponse> result =
                userProductionStatusService.getUserStatus(userId, productionId);

        assertTrue(result.isEmpty());

        verifyNoInteractions(userProductionStatusMapper);
    }

    @Test
    void updateStatusShouldThrowExceptionWhenStatusIsNull() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        null
                )
        );

        assertEquals("Status cannot be null", exception.getMessage());

        verifyNoInteractions(
                userRepository,
                productionRepository,
                userProductionStatusRepository
        );
    }

    @Test
    void updateStatusShouldThrowExceptionWhenUserNotFound() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.WATCHING
                )
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findById(userId);
        verifyNoInteractions(
                productionRepository,
                userProductionStatusRepository
        );
    }

    @Test
    void updateStatusShouldThrowExceptionWhenProductionNotFound() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.WATCHING
                )
        );

        assertEquals("Production not found", exception.getMessage());

        verify(userRepository).findById(userId);
        verify(productionRepository).findById(productionId);

        verifyNoInteractions(userProductionStatusRepository);
    }

    @Test
    void updateStatusShouldCreateNewStatusWhenNoneExists() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.empty());

        when(userProductionStatusRepository.save(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(production.getId()).thenReturn(productionId);

        when(userProductionStatusMapper.toResponse(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> {
                    UserProductionStatus status = invocation.getArgument(0);
                    return createResponse(status);
                });

        UserProductionStatusResponse result =
                userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.WATCHING
                );

        assertEquals(productionId, result.productionId());
        assertEquals("Drama Time Test", result.productionTitle());
        assertEquals(WatchStatus.WATCHING, result.status());
        assertNotNull(result.startedAt());
        assertNull(result.completedAt());

        verify(userProductionStatusRepository)
                .save(any(UserProductionStatus.class));

        verify(userProductionStatusMapper)
                .toResponse(any(UserProductionStatus.class));
    }

    @Test
    void updateStatusShouldUpdateExistingStatus() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        UserProductionStatus existingStatus = new UserProductionStatus();
        OffsetDateTime startedAt = OffsetDateTime.now().minusDays(2);

        existingStatus.setStartedAt(startedAt);
        existingStatus.setStatus(WatchStatus.WATCHING);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(production.getId()).thenReturn(productionId);

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.of(existingStatus));

        when(userProductionStatusRepository.save(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userProductionStatusMapper.toResponse(any(UserProductionStatus.class)))
                .thenAnswer(invocation ->
                        createResponse(invocation.getArgument(0)));

        UserProductionStatusResponse result =
                userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.COMPLETED
                );

        assertEquals(productionId, result.productionId());
        assertEquals(WatchStatus.COMPLETED, result.status());
        assertEquals(startedAt, result.startedAt());
        assertNotNull(result.completedAt());

        verify(userProductionStatusRepository).save(existingStatus);
        verify(userProductionStatusMapper).toResponse(existingStatus);
    }

    @Test
    void updateStatusShouldResetDatesWhenStatusIsPlanToWatch() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        UserProductionStatus existingStatus = new UserProductionStatus();
        existingStatus.setStartedAt(OffsetDateTime.now().minusDays(5));
        existingStatus.setCompletedAt(OffsetDateTime.now());

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.of(existingStatus));

        when(userProductionStatusRepository.save(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(production.getId()).thenReturn(productionId);

        when(userProductionStatusMapper.toResponse(any(UserProductionStatus.class)))
                .thenAnswer(invocation ->
                        createResponse(invocation.getArgument(0)));

        UserProductionStatusResponse result =
                userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.PLAN_TO_WATCH
                );

        assertEquals(WatchStatus.PLAN_TO_WATCH, result.status());
        assertNull(result.startedAt());
        assertNull(result.completedAt());

        verify(userProductionStatusRepository).save(existingStatus);
        verify(userProductionStatusMapper)
                .toResponse(existingStatus);
    }

    @Test
    void updateStatusShouldClearCompletedAtWhenStatusChangesToWatching() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        UserProductionStatus existingStatus = new UserProductionStatus();
        OffsetDateTime startedAt = OffsetDateTime.now().minusDays(5);

        existingStatus.setStartedAt(startedAt);
        existingStatus.setCompletedAt(OffsetDateTime.now());
        existingStatus.setStatus(WatchStatus.COMPLETED);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.of(existingStatus));

        when(userProductionStatusRepository.save(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(production.getId()).thenReturn(productionId);

        when(userProductionStatusMapper.toResponse(any(UserProductionStatus.class)))
                .thenAnswer(invocation ->
                        createResponse(invocation.getArgument(0)));

        UserProductionStatusResponse result =
                userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.WATCHING
                );

        assertEquals(WatchStatus.WATCHING, result.status());
        assertEquals(startedAt, result.startedAt());
        assertNull(result.completedAt());

        verify(userProductionStatusRepository).save(existingStatus);
        verify(userProductionStatusMapper)
                .toResponse(existingStatus);
    }

    @Test
    void updateStatusShouldClearCompletedAtWhenStatusChangesToDropped() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        UserProductionStatus existingStatus = new UserProductionStatus();
        OffsetDateTime startedAt = OffsetDateTime.now().minusDays(5);

        existingStatus.setStartedAt(startedAt);
        existingStatus.setCompletedAt(OffsetDateTime.now());
        existingStatus.setStatus(WatchStatus.COMPLETED);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.of(existingStatus));

        when(userProductionStatusRepository.save(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(production.getId()).thenReturn(productionId);

        when(userProductionStatusMapper.toResponse(any(UserProductionStatus.class)))
                .thenAnswer(invocation ->
                        createResponse(invocation.getArgument(0)));

        UserProductionStatusResponse result =
                userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.DROPPED
                );

        assertEquals(WatchStatus.DROPPED, result.status());
        assertEquals(startedAt, result.startedAt());
        assertNull(result.completedAt());

        verify(userProductionStatusRepository).save(existingStatus);
        verify(userProductionStatusMapper)
                .toResponse(existingStatus);
    }

    @Test
    void updateStatusShouldSetBothDatesWhenCompletingWithoutStartDate() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        UserProductionStatus existingStatus = new UserProductionStatus();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.of(existingStatus));

        when(userProductionStatusRepository.save(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(production.getId()).thenReturn(productionId);

        when(userProductionStatusMapper.toResponse(any(UserProductionStatus.class)))
                .thenAnswer(invocation ->
                        createResponse(invocation.getArgument(0)));

        UserProductionStatusResponse result =
                userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.COMPLETED
                );

        assertEquals(WatchStatus.COMPLETED, result.status());
        assertNotNull(result.startedAt());
        assertNotNull(result.completedAt());
        assertFalse(result.completedAt().isBefore(result.startedAt()));

        verify(userProductionStatusRepository).save(existingStatus);
        verify(userProductionStatusMapper)
                .toResponse(existingStatus);
    }

    @Test
    void updateStatusShouldCreateDroppedStatusWithoutTrackingDates() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);
        Production production = mock(Production.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(userProductionStatusRepository
                .findByUser_IdAndProduction_Id(userId, productionId))
                .thenReturn(Optional.empty());

        when(userProductionStatusRepository.save(any(UserProductionStatus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(production.getId()).thenReturn(productionId);

        when(userProductionStatusMapper.toResponse(any(UserProductionStatus.class)))
                .thenAnswer(invocation ->
                        createResponse(invocation.getArgument(0)));

        UserProductionStatusResponse result =
                userProductionStatusService.updateStatus(
                        userId,
                        productionId,
                        WatchStatus.DROPPED
                );

        assertEquals(WatchStatus.DROPPED, result.status());
        assertNull(result.startedAt());
        assertNull(result.completedAt());
        assertEquals(productionId, result.productionId());

        verify(userProductionStatusRepository)
                .save(any(UserProductionStatus.class));

        verify(userProductionStatusMapper)
                .toResponse(any(UserProductionStatus.class));
    }
}