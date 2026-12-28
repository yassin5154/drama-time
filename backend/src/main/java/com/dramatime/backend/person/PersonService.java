package com.dramatime.backend.person;

import com.dramatime.backend.person.dto.PersonCreateRequest;
import com.dramatime.backend.person.dto.PersonResponse;
import com.dramatime.backend.person.dto.PersonUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.Locale;

@Service
@Transactional
public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional(readOnly = true)
    public Page<PersonResponse> getAllPeople(Pageable pageable) {
        return personRepository.findByActiveTrue(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<PersonResponse> searchPeople(
            String name,
            Pageable pageable
    ) {
        return personRepository
                .findByOriginalNameContainingIgnoreCaseAndActiveTrue(
                        name.trim(),
                        pageable
                )
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<PersonResponse> filterByNationality(
            String nationalityCode,
            Pageable pageable
    ) {
        return personRepository
                .findByNationalityCodeIgnoreCaseAndActiveTrue(
                        nationalityCode.trim(),
                        pageable
                )
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public PersonResponse getPersonById(UUID id) {
        Person person = personRepository.findById(id)
                .filter(Person::isActive)
                .orElseThrow(() ->
                        new PersonNotFoundException(
                                "Person not found with ID: " + id
                        )
                );

        return toResponse(person);
    }

    public PersonResponse createPerson(PersonCreateRequest request) {

        Person person = new Person();

        person.setOriginalName(request.originalName().trim());
        person.setBirthDate(request.birthDate());

        person.setNationalityCode(
                request.nationalityCode() == null
                        ? null
                        : request.nationalityCode().toUpperCase(Locale.ROOT)
        );

        person.setProfileUrl(request.profileUrl());
        person.setActive(true);

        Person savedPerson = personRepository.save(person);

        return toResponse(savedPerson);
    }

    public PersonResponse updatePerson(
            UUID id,
            PersonUpdateRequest request
    ) {
        Person person = personRepository.findById(id)
                .filter(Person::isActive)
                .orElseThrow(() ->
                        new PersonNotFoundException(
                                "Person not found with ID: " + id
                        )
                );

        person.setOriginalName(request.originalName().trim());
        person.setBirthDate(request.birthDate());

        person.setNationalityCode(
                request.nationalityCode() == null
                        ? null
                        : request.nationalityCode().toUpperCase(Locale.ROOT)
        );

        person.setProfileUrl(request.profileUrl());
        person.setActive(request.active());

        Person updatedPerson = personRepository.save(person);

        return toResponse(updatedPerson);
    }

    public void deactivatePerson(UUID id) {

        Person person = personRepository.findById(id)
                .orElseThrow(() ->
                        new PersonNotFoundException(
                                "Person not found with ID: " + id
                        )
                );

        if (!person.isActive()) {
            return;
        }

        person.setActive(false);
        personRepository.save(person);
    }

    private PersonResponse toResponse(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getOriginalName(),
                person.getBirthDate(),
                person.getNationalityCode(),
                person.getProfileUrl(),
                person.isActive()
        );
    }
}