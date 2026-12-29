package com.dramatime.backend.genre;

import com.dramatime.backend.genre.dto.*;
import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.production.ProductionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class GenreService {

    private final GenreRepository genreRepository;
    private final GenreTranslationRepository genreTranslationRepository;

    private final ProductionGenreRepository productionGenreRepository;

    private final ProductionRepository productionRepository;

    public GenreService(
            GenreRepository genreRepository,
            GenreTranslationRepository genreTranslationRepository,
            ProductionGenreRepository productionGenreRepository,
            ProductionRepository productionRepository
    ) {
        this.genreRepository = genreRepository;
        this.genreTranslationRepository = genreTranslationRepository;
        this.productionGenreRepository = productionGenreRepository;
        this.productionRepository = productionRepository;
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> getAll() {
        return genreRepository.findAll(Sort.by(Sort.Direction.ASC, "slug"))
                .stream()
                .map(genre -> new GenreResponse(
                        genre.getId(),
                        genre.getSlug(),
                        genre.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public GenreDetailResponse getById(UUID id) {

        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new GenreNotFoundException(id));

        List<GenreTranslationResponse> translations =
                genreTranslationRepository.findByGenreId(id)
                        .stream()
                        .map(translation -> new GenreTranslationResponse(
                                translation.getId(),
                                translation.getLanguageCode(),
                                translation.getName()
                        ))
                        .toList();

        return new GenreDetailResponse(
                genre.getId(),
                genre.getSlug(),
                genre.getCreatedAt(),
                translations
        );
    }

    public GenreResponse create(GenreCreateRequest request) {

        String slug = request.slug().trim();

        if (genreRepository.existsBySlugIgnoreCase(slug)) {
            throw new DuplicateGenreSlugException(slug);
        }

        Genre genre = new Genre();
        genre.setSlug(slug);

        Genre savedGenre = genreRepository.saveAndFlush(genre);

        return new GenreResponse(
                savedGenre.getId(),
                savedGenre.getSlug(),
                savedGenre.getCreatedAt()
        );
    }

    public GenreResponse update(UUID id, GenreUpdateRequest request) {

        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new GenreNotFoundException(id));

        String slug = request.slug().trim();

        if (!genre.getSlug().equalsIgnoreCase(slug)
                && genreRepository.existsBySlugIgnoreCase(slug)) {
            throw new DuplicateGenreSlugException(slug);
        }

        genre.setSlug(slug);

        Genre updatedGenre = genreRepository.save(genre);

        return new GenreResponse(
                updatedGenre.getId(),
                updatedGenre.getSlug(),
                updatedGenre.getCreatedAt()
        );
    }

    public void delete(UUID id) {

        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new GenreNotFoundException(id));

        genreRepository.delete(genre);
    }

    public GenreTranslationResponse addOrUpdateTranslation(
            UUID genreId,
            GenreTranslationRequest request
    ) {
        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new GenreNotFoundException(genreId));

        String languageCode = request.languageCode().trim();
        String name = request.name().trim();

        GenreTranslation translation = genreTranslationRepository
                .findByGenreIdAndLanguageCode(genreId, languageCode)
                .orElseGet(() -> {
                    GenreTranslation newTranslation = new GenreTranslation();
                    newTranslation.setGenre(genre);
                    newTranslation.setLanguageCode(languageCode);
                    return newTranslation;
                });

        translation.setName(name);

        GenreTranslation savedTranslation =
                genreTranslationRepository.save(translation);

        return new GenreTranslationResponse(
                savedTranslation.getId(),
                savedTranslation.getLanguageCode(),
                savedTranslation.getName()
        );
    }

    public void deleteTranslation(UUID genreId, String languageCode) {

        if (!genreRepository.existsById(genreId)) {
            throw new GenreNotFoundException(genreId);
        }

        GenreTranslation translation = genreTranslationRepository
                .findByGenreIdAndLanguageCode(
                        genreId,
                        languageCode.toLowerCase().trim()
                )
                .orElseThrow(() -> new GenreTranslationNotFoundException(
                        genreId,
                        languageCode
                ));

        genreTranslationRepository.delete(translation);
    }

    public void assignGenreToProduction(UUID productionId, UUID genreId) {

        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with id: " + productionId
                ));

        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new GenreNotFoundException(genreId));

        if (productionGenreRepository.existsByProductionIdAndGenreId(
                productionId, genreId)) {
            return;
        }

        ProductionGenre productionGenre =
                new ProductionGenre(production, genre);

        productionGenreRepository.save(productionGenre);
    }

    public void removeGenreFromProduction(UUID productionId, UUID genreId) {

        ProductionGenreId id = new ProductionGenreId(
                productionId,
                genreId
        );

        if (!productionGenreRepository.existsById(id)) {
            throw new ProductionGenreAssociationNotFoundException(
                    productionId,
                    genreId
            );
        }

        productionGenreRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> getGenresByProduction(UUID productionId) {

        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with id: " + productionId
            );
        }

        return productionGenreRepository.findByProductionId(productionId)
                .stream()
                .map(productionGenre -> productionGenre.getGenre())
                .map(genre -> new GenreResponse(
                        genre.getId(),
                        genre.getSlug(),
                        genre.getCreatedAt()
                ))
                .sorted(java.util.Comparator.comparing(GenreResponse::slug))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UUID> getProductionsByGenre(UUID genreId) {

        if (!genreRepository.existsById(genreId)) {
            throw new GenreNotFoundException(genreId);
        }

        return productionGenreRepository.findByGenreId(genreId)
                .stream()
                .map(productionGenre -> productionGenre.getProduction().getId())
                .toList();
    }
}