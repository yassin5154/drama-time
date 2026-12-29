
package com.dramatime.backend.genre;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.genre.dto.GenreResponse;
import com.dramatime.backend.genre.dto.GenreDetailResponse;
import com.dramatime.backend.genre.dto.GenreTranslationResponse;

import com.dramatime.backend.production.ProductionNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GenreController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class GenreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GenreService genreService;

    @Test
    void getAllGenres_shouldReturn200() throws Exception {

        UUID id = UUID.randomUUID();

        GenreResponse response = new GenreResponse(
                id,
                "action",
                OffsetDateTime.now()
        );

        when(genreService.getAll())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/genres"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].slug").value("action"));
    }

    @Test
    void getGenreById_shouldReturn200() throws Exception {

        UUID id = UUID.randomUUID();

        GenreTranslationResponse translation = new GenreTranslationResponse(
                UUID.randomUUID(),
                "en",
                "Action"
        );

        GenreDetailResponse response = new GenreDetailResponse(
                id,
                "action",
                OffsetDateTime.now(),
                List.of(translation)
        );

        when(genreService.getById(id))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/genres/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.slug").value("action"))
                .andExpect(jsonPath("$.translations[0].languageCode").value("en"))
                .andExpect(jsonPath("$.translations[0].name").value("Action"));
    }

    @Test
    void createGenre_shouldReturn201() throws Exception {

        UUID id = UUID.randomUUID();

        GenreResponse response = new GenreResponse(
                id,
                "science-fiction",
                OffsetDateTime.now()
        );

        when(genreService.create(any()))
                .thenReturn(response);

        String requestBody = """
        {
            "slug": "science-fiction"
        }
        """;

        mockMvc.perform(post("/api/v1/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.slug").value("science-fiction"));
    }

    @Test
    void createGenre_withInvalidRequest_shouldReturn400() throws Exception {

        String requestBody = """
        {
            "slug": "Invalid Slug!"
        }
        """;

        mockMvc.perform(post("/api/v1/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.slug").exists());
    }

    @Test
    void updateGenre_shouldReturn200() throws Exception {

        UUID id = UUID.randomUUID();

        GenreResponse response = new GenreResponse(
                id,
                "historical-drama",
                OffsetDateTime.now()
        );

        when(genreService.update(eq(id), any()))
                .thenReturn(response);

        String requestBody = """
        {
            "slug": "historical-drama"
        }
        """;

        mockMvc.perform(put("/api/v1/genres/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.slug").value("historical-drama"));
    }

    @Test
    void deleteGenre_shouldReturn204() throws Exception {

        UUID id = UUID.randomUUID();

        doNothing().when(genreService).delete(id);

        mockMvc.perform(delete("/api/v1/genres/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void addOrUpdateTranslation_shouldReturn200() throws Exception {

        UUID genreId = UUID.randomUUID();

        GenreTranslationResponse response = new GenreTranslationResponse(
                UUID.randomUUID(),
                "ar",
                "أكشن"
        );

        when(genreService.addOrUpdateTranslation(eq(genreId), any()))
                .thenReturn(response);

        String requestBody = """
        {
            "languageCode": "ar",
            "name": "أكشن"
        }
        """;

        mockMvc.perform(post("/api/v1/genres/{id}/translations", genreId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.languageCode").value("ar"))
                .andExpect(jsonPath("$.name").value("أكشن"));
    }

    @Test
    void deleteTranslation_shouldReturn204() throws Exception {

        UUID genreId = UUID.randomUUID();

        doNothing().when(genreService)
                .deleteTranslation(genreId, "ar");

        mockMvc.perform(delete(
                        "/api/v1/genres/{id}/translations/{languageCode}",
                        genreId,
                        "ar"
                ))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void assignGenreToProduction_shouldReturn204() throws Exception {

        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        doNothing().when(genreService)
                .assignGenreToProduction(productionId, genreId);

        mockMvc.perform(post(
                        "/api/v1/genres/productions/{productionId}/genres/{genreId}",
                        productionId,
                        genreId
                ))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void removeGenreFromProduction_shouldReturn204() throws Exception {

        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        doNothing().when(genreService)
                .removeGenreFromProduction(productionId, genreId);

        mockMvc.perform(delete(
                        "/api/v1/genres/productions/{productionId}/genres/{genreId}",
                        productionId,
                        genreId
                ))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void getGenresByProduction_shouldReturn200() throws Exception {

        UUID productionId = UUID.randomUUID();

        GenreResponse response = new GenreResponse(
                UUID.randomUUID(),
                "action",
                OffsetDateTime.now()
        );

        when(genreService.getGenresByProduction(productionId))
                .thenReturn(List.of(response));

        mockMvc.perform(get(
                        "/api/v1/genres/productions/{productionId}",
                        productionId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("action"));
    }

    @Test
    void getProductionsByGenre_shouldReturn200() throws Exception {

        UUID genreId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(genreService.getProductionsByGenre(genreId))
                .thenReturn(List.of(productionId));

        mockMvc.perform(get(
                        "/api/v1/genres/{genreId}/productions",
                        genreId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value(productionId.toString()));
    }

    @Test
    void createGenre_withDuplicateSlug_shouldReturn409() throws Exception {

        when(genreService.create(any()))
                .thenThrow(new DuplicateGenreSlugException("action"));

        String requestBody = """
        {
            "slug": "action"
        }
        """;

        mockMvc.perform(post("/api/v1/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value("409"))
                .andExpect(jsonPath("$.message")
                        .value("A genre with this slug already exists: action"));
    }

    @Test
    void getGenreById_whenNotFound_shouldReturn404() throws Exception {

        UUID id = UUID.randomUUID();

        when(genreService.getById(id))
                .thenThrow(new GenreNotFoundException(id));

        mockMvc.perform(get("/api/v1/genres/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Genre not found with id: " + id));
    }

    @Test
    void assignGenreToProduction_whenProductionNotFound_shouldReturn404()
            throws Exception {

        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        doThrow(new ProductionNotFoundException(
                "Production not found with id: " + productionId
        )).when(genreService)
                .assignGenreToProduction(productionId, genreId);

        mockMvc.perform(post(
                        "/api/v1/genres/productions/{productionId}/genres/{genreId}",
                        productionId,
                        genreId
                ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Production not found with id: " + productionId));
    }

    @Test
    void removeGenreFromProduction_whenAssociationNotFound_shouldReturn404()
            throws Exception {

        UUID productionId = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();

        doThrow(new ProductionGenreAssociationNotFoundException(
                productionId,
                genreId
        )).when(genreService)
                .removeGenreFromProduction(productionId, genreId);

        mockMvc.perform(delete(
                        "/api/v1/genres/productions/{productionId}/genres/{genreId}",
                        productionId,
                        genreId
                ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.message").value(
                        "Genre association not found for production "
                                + productionId + " and genre " + genreId
                ));
    }
}
