package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.NetworkTranslationRequest;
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
class NetworkTranslationServiceTest {

    @Mock
    private NetworkRepository networkRepository;

    @Mock
    private NetworkTranslationRepository translationRepository;

    @InjectMocks
    private NetworkTranslationService translationService;

    private Network network;
    private UUID networkId;

    @BeforeEach
    void setUp() {
        networkId = UUID.randomUUID();

        network = new Network();
        ReflectionTestUtils.setField(network, "id", networkId);

        network.setName("TRT 1");
        network.setSlug("trt-1");
        network.setNetworkType(NetworkType.TV_CHANNEL);
        network.setActive(true);
    }

    @Test
    void getTranslationsShouldReturnAllTranslations() {
        NetworkTranslation translation = new NetworkTranslation();
        ReflectionTestUtils.setField(translation, "id", UUID.randomUUID());

        translation.setNetwork(network);
        translation.setLanguageCode("ar");
        translation.setName("القناة الأولى");

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(translationRepository.findByNetworkId(networkId))
                .thenReturn(java.util.List.of(translation));

        var result = translationService.getTranslations(networkId);

        assertEquals(1, result.size());
        assertEquals("ar", result.get(0).languageCode());
        assertEquals("القناة الأولى", result.get(0).name());
    }

    @Test
    void getTranslationShouldReturnTranslationWhenFound() {
        NetworkTranslation translation = new NetworkTranslation();
        ReflectionTestUtils.setField(translation, "id", UUID.randomUUID());

        translation.setNetwork(network);
        translation.setLanguageCode("fr");
        translation.setName("La Première Chaîne");

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(translationRepository.findByNetworkIdAndLanguageCode(
                networkId, "fr"))
                .thenReturn(Optional.of(translation));

        var result = translationService.getTranslation(networkId, "fr");

        assertEquals("fr", result.languageCode());
        assertEquals("La Première Chaîne", result.name());
    }

    @Test
    void getTranslationShouldThrowExceptionWhenNotFound() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(translationRepository.findByNetworkIdAndLanguageCode(
                networkId, "fr"))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkTranslationNotFoundException.class,
                () -> translationService.getTranslation(networkId, "fr")
        );
    }

    @Test
    void saveTranslationShouldCreateAndReturnTranslation() {
        NetworkTranslationRequest request = new NetworkTranslationRequest(
                "ar",
                "القناة الأولى",
                "القناة الوطنية المغربية"
        );

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(translationRepository.findByNetworkIdAndLanguageCode(
                networkId, "ar"))
                .thenReturn(Optional.empty());

        when(translationRepository.saveAndFlush(any(NetworkTranslation.class)))
                .thenAnswer(invocation -> {
                    NetworkTranslation saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(
                            saved, "id", UUID.randomUUID()
                    );
                    return saved;
                });

        var result = translationService.saveTranslation(networkId, request);

        assertEquals("ar", result.languageCode());
        assertEquals("القناة الأولى", result.name());
        assertEquals("القناة الوطنية المغربية", result.description());
        assertEquals(networkId, result.networkId());

        verify(translationRepository).saveAndFlush(any(NetworkTranslation.class));
    }

    @Test
    void saveTranslationShouldUpdateExistingTranslation() {
        NetworkTranslation existing = new NetworkTranslation();
        ReflectionTestUtils.setField(existing, "id", UUID.randomUUID());

        existing.setNetwork(network);
        existing.setLanguageCode("ar");
        existing.setName("الاسم القديم");

        NetworkTranslationRequest request = new NetworkTranslationRequest(
                "ar",
                "القناة الأولى",
                "وصف جديد"
        );

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(translationRepository.findByNetworkIdAndLanguageCode(
                networkId, "ar"))
                .thenReturn(Optional.of(existing));

        when(translationRepository.saveAndFlush(any(NetworkTranslation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = translationService.saveTranslation(networkId, request);

        assertEquals("القناة الأولى", result.name());
        assertEquals("وصف جديد", result.description());
        assertEquals("ar", result.languageCode());

        verify(translationRepository).saveAndFlush(existing);
    }

    @Test
    void saveTranslationShouldThrowExceptionWhenNetworkNotFound() {
        NetworkTranslationRequest request = new NetworkTranslationRequest(
                "ar",
                "القناة الأولى",
                null
        );

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkNotFoundException.class,
                () -> translationService.saveTranslation(networkId, request)
        );

        verify(translationRepository, never())
                .saveAndFlush(any(NetworkTranslation.class));
    }

    @Test
    void deleteTranslationShouldDeleteExistingTranslation() {
        NetworkTranslation translation = new NetworkTranslation();
        ReflectionTestUtils.setField(translation, "id", UUID.randomUUID());

        translation.setNetwork(network);
        translation.setLanguageCode("ar");
        translation.setName("القناة الأولى");

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(translationRepository.findByNetworkIdAndLanguageCode(
                networkId, "ar"))
                .thenReturn(Optional.of(translation));

        translationService.deleteTranslation(networkId, "ar");

        verify(translationRepository).delete(translation);
    }

    @Test
    void deleteTranslationShouldThrowExceptionWhenNotFound() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(translationRepository.findByNetworkIdAndLanguageCode(
                networkId, "ar"))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkTranslationNotFoundException.class,
                () -> translationService.deleteTranslation(networkId, "ar")
        );

        verify(translationRepository, never()).delete(any(NetworkTranslation.class));
    }

    @Test
    void getTranslationsShouldThrowExceptionWhenNetworkNotFound() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkNotFoundException.class,
                () -> translationService.getTranslations(networkId)
        );

        verify(translationRepository, never()).findByNetworkId(networkId);
    }
}