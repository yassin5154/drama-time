package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.CreateNetworkRequest;
import com.dramatime.backend.network.dto.UpdateNetworkRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NetworkServiceTest {

    @Mock
    private NetworkRepository networkRepository;

    @InjectMocks
    private NetworkService networkService;

    private Network network;
    private UUID networkId;

    @BeforeEach
    void setUp() {
        networkId = UUID.randomUUID();

        network = new Network();
        ReflectionTestUtils.setField(network, "id", networkId);
        network.setName("TRT 1");
        network.setSlug("trt-1");
        network.setCountryCode("TR");
        network.setNetworkType(NetworkType.TV_CHANNEL);
        network.setActive(true);
    }

    @Test
    void getAllNetworksShouldReturnActiveNetworks() {
        when(networkRepository.findByActiveTrue())
                .thenReturn(java.util.List.of(network));

        var result = networkService.getAllNetworks();

        assertEquals(1, result.size());
        assertEquals(networkId, result.get(0).id());
        assertEquals("TRT 1", result.get(0).name());
        assertEquals("trt-1", result.get(0).slug());
        assertEquals(NetworkType.TV_CHANNEL, result.get(0).networkType());
        assertTrue(result.get(0).active());

        verify(networkRepository).findByActiveTrue();
    }

    @Test
    void getNetworkByIdShouldReturnNetworkWhenFound() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        var result = networkService.getNetworkById(networkId);

        assertNotNull(result);
        assertEquals(networkId, result.id());
        assertEquals("TRT 1", result.name());
        assertEquals("trt-1", result.slug());

        verify(networkRepository).findByIdAndActiveTrue(networkId);
    }

    @Test
    void getNetworkByIdShouldThrowExceptionWhenNotFound() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkNotFoundException.class,
                () -> networkService.getNetworkById(networkId)
        );

        verify(networkRepository).findByIdAndActiveTrue(networkId);
    }

    @Test
    void createNetworkShouldSaveAndReturnNetwork() {
        CreateNetworkRequest request = new CreateNetworkRequest(
                "TRT 1",
                "TRT 1",
                "tr",
                NetworkType.TV_CHANNEL,
                "https://example.com/logo.png",
                "https://www.trt1.com.tr"
        );

        when(networkRepository.existsBySlugIgnoreCase("trt-1"))
                .thenReturn(false);

        when(networkRepository.saveAndFlush(any(Network.class)))
                .thenAnswer(invocation -> {
                    Network saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", networkId);
                    return saved;
                });

        var result = networkService.createNetwork(request);

        assertNotNull(result);
        assertEquals(networkId, result.id());
        assertEquals("TRT 1", result.name());
        assertEquals("trt-1", result.slug());
        assertEquals("TR", result.countryCode());
        assertEquals(NetworkType.TV_CHANNEL, result.networkType());
        assertTrue(result.active());

        verify(networkRepository).existsBySlugIgnoreCase("trt-1");
        verify(networkRepository).saveAndFlush(any(Network.class));
    }

    @Test
    void createNetworkShouldThrowExceptionWhenSlugAlreadyExists() {
        CreateNetworkRequest request = new CreateNetworkRequest(
                "TRT 1",
                "TRT 1",
                "TR",
                NetworkType.TV_CHANNEL,
                null,
                null
        );

        when(networkRepository.existsBySlugIgnoreCase("trt-1"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> networkService.createNetwork(request)
        );

        verify(networkRepository).existsBySlugIgnoreCase("trt-1");
        verify(networkRepository, never()).saveAndFlush(any(Network.class));
    }

    @Test
    void updateNetworkShouldUpdateAndReturnNetwork() {
        UpdateNetworkRequest request = new UpdateNetworkRequest(
                "TRT 1 HD",
                "TRT 1 HD",
                "tr",
                NetworkType.TV_CHANNEL,
                "https://example.com/new-logo.png",
                "https://www.trt1.com.tr"
        );

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(networkRepository.existsBySlugIgnoreCaseAndIdNot(
                "trt-1-hd", networkId))
                .thenReturn(false);

        when(networkRepository.saveAndFlush(any(Network.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = networkService.updateNetwork(networkId, request);

        assertEquals(networkId, result.id());
        assertEquals("TRT 1 HD", result.name());
        assertEquals("trt-1-hd", result.slug());
        assertEquals("TR", result.countryCode());
        assertEquals("https://example.com/new-logo.png", result.logoUrl());

        verify(networkRepository).saveAndFlush(network);
    }

    @Test
    void updateNetworkShouldThrowExceptionWhenSlugBelongsToAnotherNetwork() {
        UpdateNetworkRequest request = new UpdateNetworkRequest(
                "TRT 1",
                "atv",
                "TR",
                NetworkType.TV_CHANNEL,
                null,
                null
        );

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(networkRepository.existsBySlugIgnoreCaseAndIdNot(
                "atv", networkId))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> networkService.updateNetwork(networkId, request)
        );

        verify(networkRepository, never()).saveAndFlush(any(Network.class));
    }

    @Test
    void deactivateNetworkShouldSetActiveToFalse() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        networkService.deactivateNetwork(networkId);

        assertFalse(network.isActive());

        verify(networkRepository).findByIdAndActiveTrue(networkId);
        verify(networkRepository).save(network);
    }

    @Test
    void deactivateNetworkShouldThrowExceptionWhenNotFound() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkNotFoundException.class,
                () -> networkService.deactivateNetwork(networkId)
        );

        verify(networkRepository, never()).save(any(Network.class));
    }
}