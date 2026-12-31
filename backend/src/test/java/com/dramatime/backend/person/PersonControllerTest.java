package com.dramatime.backend.person;

import com.dramatime.backend.config.SecurityConfig;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import com.dramatime.backend.person.dto.PersonTranslationResponse;
import static org.mockito.Mockito.when;
import java.util.ArrayList;
import com.dramatime.backend.person.dto.PersonTranslationRequest;
import com.dramatime.backend.person.dto.ProductionCreditResponse;
import com.dramatime.backend.person.CreditType;
import com.dramatime.backend.person.dto.ProductionCreditRequest;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import com.dramatime.backend.person.dto.PersonResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import com.dramatime.backend.auth.CustomUserDetailsService;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.dramatime.backend.person.dto.PersonCreateRequest;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import org.springframework.http.MediaType;

import com.dramatime.backend.person.dto.PersonUpdateRequest;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@WebMvcTest(PersonController.class)
@Import(SecurityConfig.class)
class PersonControllerTest {

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private PersonService personService;

    @MockitoBean
    private PersonTranslationService translationService;

    @MockitoBean
    private ProductionCreditService creditService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllPeople_shouldReturnPagedPeople() throws Exception {
        UUID personId = UUID.randomUUID();

        PersonResponse response = new PersonResponse(
                personId,
                "Test Actor",
                null,
                "TR",
                null,
                true
        );

        Page<PersonResponse> page = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(personService.getAllPeople(any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/people"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(personId.toString()))
                .andExpect(jsonPath("$.content[0].originalName").value("Test Actor"))
                .andExpect(jsonPath("$.content[0].nationalityCode").value("TR"))
                .andExpect(jsonPath("$.content[0].active").value(true));
    }

    @Test
    void getPersonById_shouldReturnPerson() throws Exception {
        UUID personId = UUID.randomUUID();

        PersonResponse response = new PersonResponse(
                personId,
                "Test Actor",
                null,
                "TR",
                null,
                true
        );

        when(personService.getPersonById(personId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/people/{id}", personId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(personId.toString()))
                .andExpect(jsonPath("$.originalName").value("Test Actor"))
                .andExpect(jsonPath("$.nationalityCode").value("TR"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void searchPeople_shouldReturnMatchingPeople() throws Exception {
        UUID personId = UUID.randomUUID();

        PersonResponse response = new PersonResponse(
                personId,
                "Test Actor",
                null,
                "TR",
                null,
                true
        );

        Page<PersonResponse> page = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(personService.searchPeople(
                org.mockito.ArgumentMatchers.eq("Test"),
                any(Pageable.class)
        )).thenReturn(page);

        mockMvc.perform(get("/api/v1/people/search")
                        .param("name", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].originalName").value("Test Actor"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void filterByNationality_shouldReturnMatchingPeople() throws Exception {
        UUID personId = UUID.randomUUID();

        PersonResponse response = new PersonResponse(
                personId,
                "Test Actor",
                null,
                "TR",
                null,
                true
        );

        Page<PersonResponse> page = new PageImpl<>(
                List.of(response),
                PageRequest.of(0, 10),
                1
        );

        when(personService.filterByNationality(
                org.mockito.ArgumentMatchers.eq("TR"),
                any(Pageable.class)
        )).thenReturn(page);

        mockMvc.perform(get("/api/v1/people/filter")
                        .param("nationalityCode", "TR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nationalityCode").value("TR"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void createPerson_shouldReturnCreatedPerson() throws Exception {
        UUID personId = UUID.randomUUID();

        PersonResponse response = new PersonResponse(
                personId,
                "Test Actor",
                null,
                "TR",
                null,
                true
        );

        when(personService.createPerson(any(PersonCreateRequest.class)))
                .thenReturn(response);

        String requestBody = """
            {
                "originalName": "Test Actor",
                "nationalityCode": "TR"
            }
            """;

        mockMvc.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(personId.toString()))
                .andExpect(jsonPath("$.originalName").value("Test Actor"))
                .andExpect(jsonPath("$.active").value(true));

        verify(personService).createPerson(any(PersonCreateRequest.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void updatePerson_shouldReturnUpdatedPerson() throws Exception {
        UUID personId = UUID.randomUUID();

        PersonResponse response = new PersonResponse(
                personId,
                "Updated Actor",
                null,
                "FR",
                null,
                true
        );

        when(personService.updatePerson(
                org.mockito.ArgumentMatchers.eq(personId),
                any(PersonUpdateRequest.class)
        )).thenReturn(response);

        String requestBody = """
            {
                "originalName": "Updated Actor",
                "nationalityCode": "FR",
                "active": true
            }
            """;

        mockMvc.perform(put("/api/v1/people/{id}", personId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(personId.toString()))
                .andExpect(jsonPath("$.originalName").value("Updated Actor"))
                .andExpect(jsonPath("$.nationalityCode").value("FR"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void deactivatePerson_shouldReturnNoContent() throws Exception {
        UUID personId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/people/{id}", personId))
                .andExpect(status().isNoContent());

        verify(personService).deactivatePerson(personId);
    }

    @Test
    void getTranslations_shouldReturnPersonTranslations() throws Exception {
        UUID personId = UUID.randomUUID();
        UUID translationId = UUID.randomUUID();

        PersonTranslationResponse translation = new PersonTranslationResponse(
                translationId,
                "ar",
                "ممثل تجريبي",
                "سيرة ذاتية تجريبية"
        );

        when(translationService.getTranslations(personId))
                .thenReturn(List.of(translation));

        mockMvc.perform(get("/api/v1/people/{id}/translations", personId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(translationId.toString()))
                .andExpect(jsonPath("$[0].languageCode").value("ar"))
                .andExpect(jsonPath("$[0].name").value("ممثل تجريبي"))
                .andExpect(jsonPath("$[0].biography").value("سيرة ذاتية تجريبية"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void saveTranslation_shouldReturnSavedTranslation() throws Exception {
        UUID personId = UUID.randomUUID();
        UUID translationId = UUID.randomUUID();

        PersonTranslationResponse response = new PersonTranslationResponse(
                translationId,
                "fr",
                "Acteur de test",
                "Biographie de test"
        );

        when(translationService.saveTranslation(
                org.mockito.ArgumentMatchers.eq(personId),
                any(PersonTranslationRequest.class)
        )).thenReturn(response);

        String requestBody = """
            {
                "languageCode": "fr",
                "name": "Acteur de test",
                "biography": "Biographie de test"
            }
            """;

        mockMvc.perform(put("/api/v1/people/{id}/translations", personId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(translationId.toString()))
                .andExpect(jsonPath("$.languageCode").value("fr"))
                .andExpect(jsonPath("$.name").value("Acteur de test"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void deleteTranslation_shouldReturnNoContent() throws Exception {
        UUID personId = UUID.randomUUID();

        mockMvc.perform(delete(
                        "/api/v1/people/{id}/translations/{languageCode}",
                        personId,
                        "fr"
                ))
                .andExpect(status().isNoContent());

        verify(translationService).deleteTranslation(personId, "fr");
    }

    @Test
    void getCreditsByPerson_shouldReturnCredits() throws Exception {
        UUID personId = UUID.randomUUID();
        UUID creditId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        ProductionCreditResponse credit = new ProductionCreditResponse(
                creditId,
                productionId,
                "Test Drama",
                CreditType.MAIN_ROLE,
                "Ali",
                1
        );

        when(creditService.getCreditsByPerson(personId))
                .thenReturn(List.of(credit));

        mockMvc.perform(get("/api/v1/people/{id}/credits", personId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(creditId.toString()))
                .andExpect(jsonPath("$[0].productionTitle").value("Test Drama"))
                .andExpect(jsonPath("$[0].creditType").value("MAIN_ROLE"))
                .andExpect(jsonPath("$[0].characterName").value("Ali"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void addCredit_shouldReturnCreatedCredit() throws Exception {
        UUID personId = UUID.randomUUID();
        UUID creditId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        ProductionCreditResponse response = new ProductionCreditResponse(
                creditId,
                productionId,
                "Test Drama",
                CreditType.MAIN_ROLE,
                "Ali",
                1
        );

        when(creditService.addCredit(
                org.mockito.ArgumentMatchers.eq(personId),
                any(ProductionCreditRequest.class)
        )).thenReturn(response);

        String requestBody = """
            {
                "productionId": "%s",
                "creditType": "MAIN_ROLE",
                "characterName": "Ali",
                "displayOrder": 1
            }
            """.formatted(productionId);

        mockMvc.perform(post("/api/v1/people/{id}/credits", personId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(creditId.toString()))
                .andExpect(jsonPath("$.productionTitle").value("Test Drama"))
                .andExpect(jsonPath("$.creditType").value("MAIN_ROLE"))
                .andExpect(jsonPath("$.characterName").value("Ali"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void deleteCredit_shouldReturnNoContent() throws Exception {
        UUID personId = UUID.randomUUID();
        UUID creditId = UUID.randomUUID();

        mockMvc.perform(delete(
                        "/api/v1/people/{id}/credits/{creditId}",
                        personId,
                        creditId
                ))
                .andExpect(status().isNoContent());

        verify(creditService).deleteCredit(personId, creditId);
    }
}