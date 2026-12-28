package com.dramatime.backend.person;

import com.dramatime.backend.person.dto.PersonCreateRequest;
import com.dramatime.backend.person.dto.PersonUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dramatime.backend.person.dto.PersonResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonService personService;

    @BeforeEach
    void setUp() {
        // Mockito initializes the mocks automatically.
    }

    @Test
    void getAllPeople_shouldReturnActivePeople() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        Page<Person> peoplePage = new PageImpl<>(List.of(person));

        when(personRepository.findByActiveTrue(pageable))
                .thenReturn(peoplePage);

        // Act
        Page<PersonResponse> result =
                personService.getAllPeople(pageable);

        // Assert
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Actor", result.getContent().get(0).originalName());
        assertTrue(result.getContent().get(0).active());

        verify(personRepository).findByActiveTrue(pageable);
    }

    @Test
    void searchPeople_shouldTrimSearchTermAndReturnResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String searchTerm = "  Test Actor  ";

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        Page<Person> peoplePage = new PageImpl<>(List.of(person));

        when(personRepository.findByOriginalNameContainingIgnoreCaseAndActiveTrue(
                "Test Actor", pageable
        )).thenReturn(peoplePage);

        // Act
        Page<PersonResponse> result =
                personService.searchPeople(searchTerm, pageable);

        // Assert
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Actor", result.getContent().get(0).originalName());

        verify(personRepository)
                .findByOriginalNameContainingIgnoreCaseAndActiveTrue(
                        "Test Actor", pageable
                );
    }

    @Test
    void filterByNationality_shouldTrimCountryCodeAndReturnResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String nationalityCode = "  TR  ";

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setNationalityCode("TR");
        person.setActive(true);

        Page<Person> peoplePage = new PageImpl<>(List.of(person));

        when(personRepository.findByNationalityCodeIgnoreCaseAndActiveTrue(
                "TR", pageable
        )).thenReturn(peoplePage);

        // Act
        Page<PersonResponse> result =
                personService.filterByNationality(nationalityCode, pageable);

        // Assert
        assertEquals(1, result.getTotalElements());
        assertEquals("TR", result.getContent().get(0).nationalityCode());

        verify(personRepository)
                .findByNationalityCodeIgnoreCaseAndActiveTrue("TR", pageable);
    }

    @Test
    void getPersonById_shouldReturnActivePerson() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act
        PersonResponse result = personService.getPersonById(personId);

        // Assert
        assertEquals("Test Actor", result.originalName());
        assertTrue(result.active());

        verify(personRepository).findById(personId);
    }

    @Test
    void getPersonById_shouldThrowExceptionWhenPersonDoesNotExist() {
        // Arrange
        UUID personId = UUID.randomUUID();

        when(personRepository.findById(personId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                PersonNotFoundException.class,
                () -> personService.getPersonById(personId)
        );

        verify(personRepository).findById(personId);
    }

    @Test
    void getPersonById_shouldThrowExceptionWhenPersonIsInactive() {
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
                () -> personService.getPersonById(personId)
        );

        verify(personRepository).findById(personId);
    }

    @Test
    void createPerson_shouldNormalizeAndSavePerson() {
        // Arrange
        PersonCreateRequest request = new PersonCreateRequest(
                "  Test Actor  ",
                LocalDate.of(1990, 5, 15),
                "tr",
                "https://example.com/profile.jpg"
        );

        when(personRepository.save(any(Person.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PersonResponse result = personService.createPerson(request);

        // Assert
        assertEquals("Test Actor", result.originalName());
        assertEquals(LocalDate.of(1990, 5, 15), result.birthDate());
        assertEquals("TR", result.nationalityCode());
        assertEquals("https://example.com/profile.jpg", result.profileUrl());
        assertTrue(result.active());

        verify(personRepository).save(any(Person.class));
    }

    @Test
    void updatePerson_shouldUpdateAndNormalizeActivePerson() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Old Actor Name");
        person.setActive(true);

        PersonUpdateRequest request = new PersonUpdateRequest(
                "  Updated Actor Name  ",
                LocalDate.of(1992, 8, 20),
                "fr",
                "https://example.com/updated.jpg",
                true
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(personRepository.save(any(Person.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PersonResponse result = personService.updatePerson(personId, request);

        // Assert
        assertEquals("Updated Actor Name", result.originalName());
        assertEquals(LocalDate.of(1992, 8, 20), result.birthDate());
        assertEquals("FR", result.nationalityCode());
        assertEquals("https://example.com/updated.jpg", result.profileUrl());
        assertTrue(result.active());

        verify(personRepository).findById(personId);
        verify(personRepository).save(person);
    }

    @Test
    void updatePerson_shouldThrowExceptionWhenPersonIsInactive() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Inactive Actor");
        person.setActive(false);

        PersonUpdateRequest request = new PersonUpdateRequest(
                "Updated Name",
                null,
                "TR",
                null,
                true
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act & Assert
        assertThrows(
                PersonNotFoundException.class,
                () -> personService.updatePerson(personId, request)
        );

        verify(personRepository).findById(personId);
        verify(personRepository, never()).save(any(Person.class));
    }

    @Test
    void deactivatePerson_shouldDeactivateAndSaveActivePerson() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act
        personService.deactivatePerson(personId);

        // Assert
        assertFalse(person.isActive());

        verify(personRepository).findById(personId);
        verify(personRepository).save(person);
    }

    @Test
    void deactivatePerson_shouldNotSaveWhenAlreadyInactive() {
        // Arrange
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Inactive Actor");
        person.setActive(false);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act
        personService.deactivatePerson(personId);

        // Assert
        assertFalse(person.isActive());

        verify(personRepository).findById(personId);
        verify(personRepository, never()).save(any(Person.class));
    }
}