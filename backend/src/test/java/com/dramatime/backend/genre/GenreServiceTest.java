package com.dramatime.backend.genre;

import com.dramatime.backend.genre.dto.*;
import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.production.ProductionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenreServiceTest {

    @Mock
    private GenreRepository genreRepository;

    @Mock
    private GenreTranslationRepository genreTranslationRepository;

    @Mock
    private ProductionGenreRepository productionGenreRepository;

    @Mock
    private ProductionRepository productionRepository;

    @InjectMocks
    private GenreService genreService;

    @BeforeEach
    void setUp() {
        // Test setup will go here.
    }

    @Test
    void getAllShouldReturnGenresSortedBySlug() {
        Genre drama = org.mockito.Mockito.mock(Genre.class);
        Genre comedy = org.mockito.Mockito.mock(Genre.class);

        when(drama.getId()).thenReturn(java.util.UUID.randomUUID());
        when(drama.getSlug()).thenReturn("drama");

        when(comedy.getId()).thenReturn(java.util.UUID.randomUUID());
        when(comedy.getSlug()).thenReturn("comedy");

        when(genreRepository.findAll(Sort.by("slug")))
                .thenReturn(List.of(comedy, drama));

        List<GenreResponse> result = genreService.getAll();

        assertEquals(2, result.size());
        assertEquals("comedy", result.get(0).slug());
        assertEquals("drama", result.get(1).slug());

        verify(genreRepository).findAll(Sort.by("slug"));
    }

    @Test
    void getByIdShouldReturnGenreWithTranslations() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(genre.getId()).thenReturn(genreId);
        when(genre.getSlug()).thenReturn("drama");

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        GenreTranslation translation =
                org.mockito.Mockito.mock(GenreTranslation.class);

        when(translation.getId()).thenReturn(UUID.randomUUID());
        when(translation.getLanguageCode()).thenReturn("en");
        when(translation.getName()).thenReturn("Drama");

        when(genreTranslationRepository.findByGenreId(genreId))
                .thenReturn(List.of(translation));

        GenreDetailResponse result = genreService.getById(genreId);

        assertEquals(genreId, result.id());
        assertEquals("drama", result.slug());
        assertEquals(1, result.translations().size());
        assertEquals("en", result.translations().get(0).languageCode());
        assertEquals("Drama", result.translations().get(0).name());
    }

    @Test
    void getByIdShouldThrowWhenGenreDoesNotExist() {
        UUID genreId = UUID.randomUUID();

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                GenreNotFoundException.class,
                () -> genreService.getById(genreId)
        );

        verify(genreTranslationRepository, never())
                .findByGenreId(genreId);
    }

    @Test
    void createShouldSaveGenreWithNormalizedSlug() {
        GenreCreateRequest request = new GenreCreateRequest("  science-fiction  ");

        when(genreRepository.existsBySlugIgnoreCase("science-fiction"))
                .thenReturn(false);

        when(genreRepository.saveAndFlush(any(Genre.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        GenreResponse result = genreService.create(request);

        assertEquals("science-fiction", result.slug());

        verify(genreRepository).saveAndFlush(any(Genre.class));
    }

    @Test
    void createShouldThrowWhenSlugAlreadyExists() {
        GenreCreateRequest request = new GenreCreateRequest("drama");

        when(genreRepository.existsBySlugIgnoreCase("drama"))
                .thenReturn(true);

        assertThrows(
                DuplicateGenreSlugException.class,
                () -> genreService.create(request)
        );

        verify(genreRepository, never()).save(any(Genre.class));
    }

    @Test
    void updateShouldSaveGenreWithNormalizedSlug() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        when(genre.getId()).thenReturn(genreId);
        when(genre.getSlug()).thenReturn("drama");

        GenreUpdateRequest request =
                new GenreUpdateRequest("  science-fiction  ");

        when(genreRepository.existsBySlugIgnoreCase("science-fiction"))
                .thenReturn(false);

        when(genreRepository.save(genre)).thenAnswer(invocation -> {
            when(genre.getSlug()).thenReturn("science-fiction");
            return genre;
        });

        GenreResponse result = genreService.update(genreId, request);

        verify(genre).setSlug("science-fiction");

        assertEquals(genreId, result.id());
        assertEquals("science-fiction", result.slug());
    }

    @Test
    void updateShouldAllowKeepingSameSlug() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        when(genre.getId()).thenReturn(genreId);
        when(genre.getSlug()).thenReturn("drama");

        GenreUpdateRequest request = new GenreUpdateRequest("drama");

        when(genreRepository.save(genre)).thenAnswer(invocation -> genre);

        GenreResponse result = genreService.update(genreId, request);

        verify(genreRepository, never())
                .existsBySlugIgnoreCase("drama");

        assertEquals("drama", result.slug());
    }

    @Test
    void updateShouldThrowWhenGenreDoesNotExist() {
        UUID genreId = UUID.randomUUID();

        GenreUpdateRequest request =
                new GenreUpdateRequest("science-fiction");

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                GenreNotFoundException.class,
                () -> genreService.update(genreId, request)
        );

        verify(genreRepository, never()).save(any(Genre.class));
    }

    @Test
    void updateShouldThrowWhenSlugBelongsToAnotherGenre() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        when(genre.getSlug()).thenReturn("drama");

        GenreUpdateRequest request =
                new GenreUpdateRequest("comedy");

        when(genreRepository.existsBySlugIgnoreCase("comedy"))
                .thenReturn(true);

        assertThrows(
                DuplicateGenreSlugException.class,
                () -> genreService.update(genreId, request)
        );

        verify(genreRepository, never()).save(genre);
    }

    @Test
    void deleteShouldRemoveExistingGenre() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        genreService.delete(genreId);

        verify(genreRepository).delete(genre);
    }

    @Test
    void deleteShouldThrowWhenGenreDoesNotExist() {
        UUID genreId = UUID.randomUUID();

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                GenreNotFoundException.class,
                () -> genreService.delete(genreId)
        );

        verify(genreRepository, never()).delete(any(Genre.class));
    }

    @Test
    void addOrUpdateTranslationShouldCreateNewTranslation() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        when(genreTranslationRepository
                .findByGenreIdAndLanguageCode(genreId, "en"))
                .thenReturn(java.util.Optional.empty());

        when(genreTranslationRepository.save(any(GenreTranslation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        GenreTranslationRequest request =
                new GenreTranslationRequest("en", "Drama");

        GenreTranslationResponse result =
                genreService.addOrUpdateTranslation(genreId, request);

        assertEquals("en", result.languageCode());
        assertEquals("Drama", result.name());

        verify(genreTranslationRepository)
                .save(any(GenreTranslation.class));
    }

    @Test
    void addOrUpdateTranslationShouldUpdateExistingTranslation() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);
        GenreTranslation translation =
                org.mockito.Mockito.mock(GenreTranslation.class);

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        when(genreTranslationRepository
                .findByGenreIdAndLanguageCode(genreId, "en"))
                .thenReturn(java.util.Optional.of(translation));

        when(genreTranslationRepository.save(translation))
                .thenReturn(translation);

        GenreTranslationRequest request =
                new GenreTranslationRequest("en", "Dramatic");

        genreService.addOrUpdateTranslation(genreId, request);

        verify(translation).setName("Dramatic");
        verify(genreTranslationRepository).save(translation);
    }

    @Test
    void deleteTranslationShouldRemoveExistingTranslation() {
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);
        GenreTranslation translation =
                org.mockito.Mockito.mock(GenreTranslation.class);

        when(genreRepository.existsById(genreId))
                .thenReturn(true);

        when(genreTranslationRepository
                .findByGenreIdAndLanguageCode(genreId, "en"))
                .thenReturn(java.util.Optional.of(translation));

        genreService.deleteTranslation(genreId, "en");

        verify(genreTranslationRepository).delete(translation);
    }

    @Test
    void deleteTranslationShouldThrowWhenTranslationDoesNotExist() {
        UUID genreId = UUID.randomUUID();

        when(genreRepository.existsById(genreId))
                .thenReturn(true);

        when(genreTranslationRepository
                .findByGenreIdAndLanguageCode(genreId, "en"))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                GenreTranslationNotFoundException.class,
                () -> genreService.deleteTranslation(genreId, "en")
        );

        verify(genreTranslationRepository, never())
                .delete(any(GenreTranslation.class));
    }

    @Test
    void assignGenreToProductionShouldSaveNewAssociation() {
        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        Production production =
                org.mockito.Mockito.mock(Production.class);
        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.of(production));

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        when(productionGenreRepository
                .existsByProductionIdAndGenreId(productionId, genreId))
                .thenReturn(false);

        genreService.assignGenreToProduction(productionId, genreId);

        verify(productionGenreRepository).save(any(ProductionGenre.class));
    }

    @Test
    void assignGenreToProductionShouldIgnoreExistingAssociation() {
        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        Production production =
                org.mockito.Mockito.mock(Production.class);
        Genre genre = org.mockito.Mockito.mock(Genre.class);

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.of(production));

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.of(genre));

        when(productionGenreRepository
                .existsByProductionIdAndGenreId(productionId, genreId))
                .thenReturn(true);

        genreService.assignGenreToProduction(productionId, genreId);

        verify(productionGenreRepository, never())
                .save(any(ProductionGenre.class));
    }

    @Test
    void removeGenreFromProductionShouldDeleteExistingAssociation() {
        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        ProductionGenreId associationId =
                new ProductionGenreId(productionId, genreId);

        when(productionGenreRepository.existsById(associationId))
                .thenReturn(true);

        genreService.removeGenreFromProduction(productionId, genreId);

        verify(productionGenreRepository).deleteById(associationId);
    }

    @Test
    void getGenresByProductionShouldReturnAssignedGenres() {
        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);
        ProductionGenre association =
                org.mockito.Mockito.mock(ProductionGenre.class);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(association.getGenre()).thenReturn(genre);
        when(genre.getId()).thenReturn(genreId);
        when(genre.getSlug()).thenReturn("drama");

        when(productionGenreRepository.findByProductionId(productionId))
                .thenReturn(List.of(association));

        List<GenreResponse> result =
                genreService.getGenresByProduction(productionId);

        assertEquals(1, result.size());
        assertEquals(genreId, result.get(0).id());
        assertEquals("drama", result.get(0).slug());
    }

    @Test
    void getProductionsByGenreShouldReturnProductionIds() {
        UUID genreId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Genre genre = org.mockito.Mockito.mock(Genre.class);
        Production production =
                org.mockito.Mockito.mock(Production.class);

        ProductionGenre association =
                org.mockito.Mockito.mock(ProductionGenre.class);

        when(genreRepository.existsById(genreId))
                .thenReturn(true);

        when(association.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);

        when(productionGenreRepository.findByGenreId(genreId))
                .thenReturn(List.of(association));

        List<UUID> result =
                genreService.getProductionsByGenre(genreId);

        assertEquals(1, result.size());
        assertEquals(productionId, result.get(0));
    }

    @Test
    void getProductionsByGenreShouldThrowWhenGenreDoesNotExist() {
        UUID genreId = UUID.randomUUID();

        when(genreRepository.existsById(genreId))
                .thenReturn(false);

        assertThrows(
                GenreNotFoundException.class,
                () -> genreService.getProductionsByGenre(genreId)
        );

        verify(productionGenreRepository, never())
                .findByGenreId(genreId);
    }

    @Test
    void assignGenreToProductionShouldThrowWhenProductionDoesNotExist() {
        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                ProductionNotFoundException.class,
                () -> genreService.assignGenreToProduction(productionId, genreId)
        );

        verify(genreRepository, never()).findById(genreId);
        verify(productionGenreRepository, never())
                .save(any(ProductionGenre.class));
    }

    @Test
    void assignGenreToProductionShouldThrowWhenGenreDoesNotExist() {
        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        Production production =
                org.mockito.Mockito.mock(Production.class);

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.of(production));

        when(genreRepository.findById(genreId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                GenreNotFoundException.class,
                () -> genreService.assignGenreToProduction(productionId, genreId)
        );

        verify(productionGenreRepository, never())
                .save(any(ProductionGenre.class));
    }

    @Test
    void removeGenreFromProductionShouldThrowWhenAssociationDoesNotExist() {
        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        ProductionGenreId associationId =
                new ProductionGenreId(productionId, genreId);

        when(productionGenreRepository.existsById(associationId))
                .thenReturn(false);

        assertThrows(
                ProductionGenreAssociationNotFoundException.class,
                () -> genreService.removeGenreFromProduction(productionId, genreId)
        );

        verify(productionGenreRepository, never())
                .deleteById(associationId);
    }

    @Test
    void getGenresByProductionShouldThrowWhenProductionDoesNotExist() {
        UUID productionId = UUID.randomUUID();

        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(
                ProductionNotFoundException.class,
                () -> genreService.getGenresByProduction(productionId)
        );

        verify(productionGenreRepository, never())
                .findByProductionId(productionId);
    }
}