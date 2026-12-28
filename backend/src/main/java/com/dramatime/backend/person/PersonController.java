
package com.dramatime.backend.person;

import com.dramatime.backend.person.dto.PersonCreateRequest;
import com.dramatime.backend.person.dto.PersonResponse;
import com.dramatime.backend.person.dto.PersonTranslationRequest;
import com.dramatime.backend.person.dto.PersonTranslationResponse;
import com.dramatime.backend.person.dto.PersonUpdateRequest;
import com.dramatime.backend.person.dto.ProductionCreditRequest;
import com.dramatime.backend.person.dto.ProductionCreditResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/people")
@Validated
public class PersonController {

    private final PersonService personService;
    private final PersonTranslationService translationService;
    private final ProductionCreditService creditService;

    public PersonController(
            PersonService personService,
            PersonTranslationService translationService,
            ProductionCreditService creditService
    ) {
        this.personService = personService;
        this.translationService = translationService;
        this.creditService = creditService;
    }

    @GetMapping
    public Page<PersonResponse> getAllPeople(Pageable pageable) {
        return personService.getAllPeople(pageable);
    }

    @GetMapping("/{id}")
    public PersonResponse getPersonById(@PathVariable("id") UUID id) {
        return personService.getPersonById(id);
    }

    @GetMapping("/search")
    public Page<PersonResponse> searchPeople(
            @RequestParam("name")
            @NotBlank
            @Size(max = 255)
            String name,
            Pageable pageable
    ) {
        return personService.searchPeople(name, pageable);
    }

    @GetMapping("/filter")
    public Page<PersonResponse> filterByNationality(
            @RequestParam("nationalityCode")
            @Pattern(regexp = "^[A-Za-z]{2}$")
            String nationalityCode,
            Pageable pageable
    ) {
        return personService.filterByNationality(
                nationalityCode,
                pageable
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonResponse createPerson(
            @Valid @RequestBody PersonCreateRequest request
    ) {
        return personService.createPerson(request);
    }

    @PutMapping("/{id}")
    public PersonResponse updatePerson(
            @PathVariable("id") UUID id,
            @Valid @RequestBody PersonUpdateRequest request
    ) {
        return personService.updatePerson(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivatePerson(@PathVariable("id") UUID id) {
        personService.deactivatePerson(id);
    }

    @GetMapping("/{id}/translations")
    public List<PersonTranslationResponse> getTranslations(
            @PathVariable("id") UUID id
    ) {
        return translationService.getTranslations(id);
    }

    @PutMapping("/{id}/translations")
    public PersonTranslationResponse saveTranslation(
            @PathVariable("id") UUID id,
            @Valid @RequestBody PersonTranslationRequest request
    ) {
        return translationService.saveTranslation(id, request);
    }

    @DeleteMapping("/{id}/translations/{languageCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTranslation(
            @PathVariable("id") UUID id,
            @PathVariable("languageCode")
            @Pattern(regexp = "^(ar|fr|en)$")
            String languageCode
    ) {
        translationService.deleteTranslation(id, languageCode);
    }

    @GetMapping("/{id}/credits")
    public List<ProductionCreditResponse> getCreditsByPerson(
            @PathVariable("id") UUID id
    ) {
        return creditService.getCreditsByPerson(id);
    }

    @PostMapping("/{id}/credits")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionCreditResponse addCredit(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ProductionCreditRequest request
    ) {
        return creditService.addCredit(id, request);
    }

    @DeleteMapping("/{id}/credits/{creditId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCredit(
            @PathVariable("id") UUID id,
            @PathVariable("creditId") UUID creditId
    ) {
        creditService.deleteCredit(id, creditId);
    }
}
