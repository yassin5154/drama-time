package com.dramatime.backend.network;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NetworkRepository extends JpaRepository<Network, UUID> {

    Optional<Network> findBySlugIgnoreCase(String slug);

    boolean existsBySlugIgnoreCase(String slug);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, UUID id);

    List<Network> findByActiveTrue();

    Optional<Network> findByIdAndActiveTrue(UUID id);
}