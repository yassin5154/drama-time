package com.dramatime.backend.person;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PersonRepository extends JpaRepository<Person, UUID> {

    Page<Person> findByOriginalNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    Page<Person> findByNationalityCodeIgnoreCase(
            String nationalityCode,
            Pageable pageable
    );

    Page<Person> findByActiveTrue(Pageable pageable);

    Page<Person> findByOriginalNameContainingIgnoreCaseAndActiveTrue(
            String name,
            Pageable pageable
    );

    Page<Person> findByNationalityCodeIgnoreCaseAndActiveTrue(
            String nationalityCode,
            Pageable pageable
    );
}