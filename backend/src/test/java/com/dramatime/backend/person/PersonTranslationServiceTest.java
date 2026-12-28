package com.dramatime.backend.person;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.dramatime.backend.person.dto.PersonTranslationResponse;

import static org.junit.jupiter.api.Assertions.*;

import com.dramatime.backend.person.dto.PersonTranslationRequest;
import java.util.Locale;

@ExtendWith(MockitoExtension.class)
class PersonTranslationServiceTest {

    @Mock
    private PersonTranslationRepository translationRepository;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonTranslationService translationService;

    @Test
    void getTranslations_shouldReturnPersonTranslations() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        PersonTranslation arabic = new PersonTranslation();
        arabic.setLanguageCode("ar");
        arabic.setName("ممثل تجريبي");
        arabic.setBiography("سيرة ذاتية تجريبية");

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(translationRepository.findByPersonId(personId))
                .thenReturn(List.of(arabic));

        // Act
        List<PersonTranslationResponse> result =
                translationService.getTranslations(personId);

        // Assert
        assertEquals(1, result.size());
        assertEquals("ar", result.get(0).languageCode());
        assertEquals("ممثل تجريبي", result.get(0).name());
        assertEquals("سيرة ذاتية تجريبية", result.get(0).biography());

        verify(personRepository).findById(personId);
        verify(translationRepository).findByPersonId(personId);
    }

    @Test
    void getTranslations_shouldThrowExceptionWhenPersonIsInactive() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Inactive Actor");
        person.setActive(false);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act & Assert
        assertThrows(
                PersonNotFoundException.class,
                () -> translationService.getTranslations(personId)
        );

        verify(personRepository).findById(personId);
        verify(translationRepository, never()).findByPersonId(any(UUID.class));
    }

    @Test
    void saveTranslation_shouldCreateAndNormalizeTranslation() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        PersonTranslationRequest request = new PersonTranslationRequest(
                "AR",
                "  ممثل تجريبي  ",
                "سيرة ذاتية تجريبية"
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(translationRepository.findByPersonIdAndLanguageCode(personId, "ar"))
                .thenReturn(Optional.empty());

        when(translationRepository.save(any(PersonTranslation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PersonTranslationResponse result =
                translationService.saveTranslation(personId, request);

        // Assert
        assertEquals("ar", result.languageCode());
        assertEquals("ممثل تجريبي", result.name());
        assertEquals("سيرة ذاتية تجريبية", result.biography());

        verify(personRepository).findById(personId);
        verify(translationRepository)
                .findByPersonIdAndLanguageCode(personId, "ar");
        verify(translationRepository).save(any(PersonTranslation.class));
    }

    @Test
    void saveTranslation_shouldUpdateExistingTranslation() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        PersonTranslation existingTranslation = new PersonTranslation();
        existingTranslation.setLanguageCode("ar");
        existingTranslation.setName("الاسم القديم");
        existingTranslation.setBiography("السيرة القديمة");

        PersonTranslationRequest request = new PersonTranslationRequest(
                "ar",
                "الاسم الجديد",
                "السيرة الجديدة"
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(translationRepository.findByPersonIdAndLanguageCode(personId, "ar"))
                .thenReturn(Optional.of(existingTranslation));

        when(translationRepository.save(any(PersonTranslation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PersonTranslationResponse result =
                translationService.saveTranslation(personId, request);

        // Assert
        assertEquals("ar", result.languageCode());
        assertEquals("الاسم الجديد", result.name());
        assertEquals("السيرة الجديدة", result.biography());

        verify(translationRepository).save(existingTranslation);
    }

    @Test
    void saveTranslation_shouldThrowExceptionWhenPersonIsInactive() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Inactive Actor");
        person.setActive(false);

        PersonTranslationRequest request = new PersonTranslationRequest(
                "ar",
                "ممثل تجريبي",
                "سيرة تجريبية"
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act & Assert
        assertThrows(
                PersonNotFoundException.class,
                () -> translationService.saveTranslation(personId, request)
        );

        verify(personRepository).findById(personId);
        verify(translationRepository, never())
                .save(any(PersonTranslation.class));
    }

    @Test
    void deleteTranslation_shouldDeleteExistingTranslation() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        PersonTranslation translation = new PersonTranslation();
        translation.setLanguageCode("ar");
        translation.setName("ممثل تجريبي");

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(translationRepository.findByPersonIdAndLanguageCode(personId, "ar"))
                .thenReturn(Optional.of(translation));

        // Act
        translationService.deleteTranslation(personId, "AR");

        // Assert
        verify(personRepository).findById(personId);
        verify(translationRepository)
                .findByPersonIdAndLanguageCode(personId, "ar");
        verify(translationRepository).delete(translation);
    }

    @Test
    void deleteTranslation_shouldThrowExceptionWhenTranslationDoesNotExist() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(translationRepository.findByPersonIdAndLanguageCode(personId, "fr"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                PersonTranslationNotFoundException.class,
                () -> translationService.deleteTranslation(personId, "FR")
        );

        verify(translationRepository, never()).delete(any(PersonTranslation.class));
    }

    @Test
    void deleteTranslation_shouldThrowExceptionWhenPersonIsInactive() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Inactive Actor");
        person.setActive(false);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act & Assert
        assertThrows(
                PersonNotFoundException.class,
                () -> translationService.deleteTranslation(personId, "ar")
        );

        verify(personRepository).findById(personId);
        verify(translationRepository, never())
                .findByPersonIdAndLanguageCode(any(UUID.class), anyString());
        verify(translationRepository, never()).delete(any(PersonTranslation.class));
    }
}