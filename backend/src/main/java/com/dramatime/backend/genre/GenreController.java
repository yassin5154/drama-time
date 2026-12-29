package com.dramatime.backend.genre;

import com.dramatime.backend.genre.dto.GenreCreateRequest;
import com.dramatime.backend.genre.dto.GenreDetailResponse;
import com.dramatime.backend.genre.dto.GenreResponse;
import com.dramatime.backend.genre.dto.GenreUpdateRequest;
import com.dramatime.backend.genre.dto.GenreTranslationRequest;
import com.dramatime.backend.genre.dto.GenreTranslationResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/genres")
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    public List<GenreResponse> getAllGenres() {
        return genreService.getAll();
    }

    @GetMapping("/{id}")
    public GenreDetailResponse getGenreById(@PathVariable UUID id) {
        return genreService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GenreResponse createGenre(
            @Valid @RequestBody GenreCreateRequest request
    ) {
        return genreService.create(request);
    }

    @PutMapping("/{id}")
    public GenreResponse updateGenre(
            @PathVariable UUID id,
            @Valid @RequestBody GenreUpdateRequest request
    ) {
        return genreService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGenre(@PathVariable UUID id) {
        genreService.delete(id);
    }

    @PostMapping("/{id}/translations")
    public GenreTranslationResponse addOrUpdateTranslation(
            @PathVariable UUID id,
            @Valid @RequestBody GenreTranslationRequest request
    ) {
        return genreService.addOrUpdateTranslation(id, request);
    }

    @DeleteMapping("/{id}/translations/{languageCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTranslation(
            @PathVariable UUID id,
            @PathVariable String languageCode
    ) {
        genreService.deleteTranslation(id, languageCode);
    }

    @PostMapping("/productions/{productionId}/genres/{genreId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignGenreToProduction(
            @PathVariable UUID productionId,
            @PathVariable UUID genreId
    ) {
        genreService.assignGenreToProduction(productionId, genreId);
    }

    @DeleteMapping("/productions/{productionId}/genres/{genreId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeGenreFromProduction(
            @PathVariable UUID productionId,
            @PathVariable UUID genreId
    ) {
        genreService.removeGenreFromProduction(productionId, genreId);
    }

    @GetMapping("/productions/{productionId}")
    public List<GenreResponse> getGenresByProduction(
            @PathVariable UUID productionId
    ) {
        return genreService.getGenresByProduction(productionId);
    }

    @GetMapping("/{genreId}/productions")
    public List<UUID> getProductionsByGenre(
            @PathVariable UUID genreId
    ) {
        return genreService.getProductionsByGenre(genreId);
    }
}