package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.NetworkTranslationRequest;
import com.dramatime.backend.network.dto.NetworkTranslationResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/networks/{networkId}/translations")
public class NetworkTranslationController {

    private final NetworkTranslationService translationService;

    public NetworkTranslationController(
            NetworkTranslationService translationService
    ) {
        this.translationService = translationService;
    }

    @GetMapping
    public List<NetworkTranslationResponse> getTranslations(
            @PathVariable UUID networkId
    ) {
        return translationService.getTranslations(networkId);
    }

    @GetMapping("/{languageCode}")
    public NetworkTranslationResponse getTranslation(
            @PathVariable UUID networkId,
            @PathVariable String languageCode
    ) {
        return translationService.getTranslation(networkId, languageCode);
    }

    @PutMapping
    public NetworkTranslationResponse saveTranslation(
            @PathVariable UUID networkId,
            @Valid @RequestBody NetworkTranslationRequest request
    ) {
        return translationService.saveTranslation(networkId, request);
    }

    @DeleteMapping("/{languageCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTranslation(
            @PathVariable UUID networkId,
            @PathVariable String languageCode
    ) {
        translationService.deleteTranslation(networkId, languageCode);
    }
}