package com.dramatime.backend.season;

import com.dramatime.backend.season.dto.CreateSeasonRequest;
import com.dramatime.backend.season.dto.SeasonResponse;
import com.dramatime.backend.season.dto.UpdateSeasonRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class SeasonController {

    private final SeasonService seasonService;

    public SeasonController(SeasonService seasonService) {
        this.seasonService = seasonService;
    }

    @GetMapping("/api/v1/productions/{productionId}/seasons")
    public List<SeasonResponse> getSeasonsByProduction(
            @PathVariable UUID productionId
    ) {
        return seasonService.getSeasonsByProduction(productionId);
    }

    @GetMapping("/api/v1/seasons/{id}")
    public SeasonResponse getSeasonById(@PathVariable UUID id) {
        return seasonService.getSeasonById(id);
    }

    @PostMapping("/api/v1/productions/{productionId}/seasons")
    @ResponseStatus(HttpStatus.CREATED)
    public SeasonResponse createSeason(
            @PathVariable UUID productionId,
            @Valid @RequestBody CreateSeasonRequest request
    ) {
        return seasonService.createSeason(productionId, request);
    }

    @PutMapping("/api/v1/seasons/{id}")
    public SeasonResponse updateSeason(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSeasonRequest request
    ) {
        return seasonService.updateSeason(id, request);
    }

    @DeleteMapping("/api/v1/seasons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSeason(@PathVariable UUID id) {
        seasonService.deleteSeason(id);
    }
}