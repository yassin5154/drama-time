
package com.dramatime.backend.person;

import com.dramatime.backend.person.dto.PersonTranslationRequest;
import com.dramatime.backend.person.dto.PersonTranslationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class PersonTranslationService {

    private final PersonTranslationRepository translationRepository;
    private final PersonRepository personRepository;

    public PersonTranslationService(
            PersonTranslationRepository translationRepository,
            PersonRepository personRepository
    ) {
        this.translationRepository = translationRepository;
        this.personRepository = personRepository;
    }

    @Transactional(readOnly = true)
    public List<PersonTranslationResponse> getTranslations(UUID personId) {

        personRepository.findById(personId)
                .filter(Person::isActive)
                .orElseThrow(() ->
                        new PersonNotFoundException(
                                "Person not found with ID: " + personId
                        )
                );

        return translationRepository.findByPersonId(personId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PersonTranslationResponse saveTranslation(
            UUID personId,
            PersonTranslationRequest request
    ) {
        Person person = personRepository.findById(personId)
                .filter(Person::isActive)
                .orElseThrow(() ->
                        new PersonNotFoundException(
                                "Person not found with ID: " + personId
                        )
                );

        String languageCode =
                request.languageCode().toLowerCase(Locale.ROOT);

        PersonTranslation translation = translationRepository
                .findByPersonIdAndLanguageCode(personId, languageCode)
                .orElseGet(PersonTranslation::new);

        translation.setPerson(person);
        translation.setLanguageCode(languageCode);
        translation.setName(request.name().trim());
        translation.setBiography(request.biography());

        PersonTranslation savedTranslation =
                translationRepository.save(translation);

        return toResponse(savedTranslation);
    }

    public void deleteTranslation(UUID personId, String languageCode) {

        personRepository.findById(personId)
                .filter(Person::isActive)
                .orElseThrow(() ->
                        new PersonNotFoundException(
                                "Person not found with ID: " + personId
                        )
                );

        String normalizedLanguageCode =
                languageCode.toLowerCase(Locale.ROOT);

        PersonTranslation translation = translationRepository
                .findByPersonIdAndLanguageCode(
                        personId,
                        normalizedLanguageCode
                )
                .orElseThrow(() ->
                        new PersonTranslationNotFoundException(
                                "Translation not found for language: "
                                        + normalizedLanguageCode
                        )
                );

        translationRepository.delete(translation);
    }

    private PersonTranslationResponse toResponse(
            PersonTranslation translation
    ) {
        return new PersonTranslationResponse(
                translation.getId(),
                translation.getLanguageCode(),
                translation.getName(),
                translation.getBiography()
        );
    }
}
