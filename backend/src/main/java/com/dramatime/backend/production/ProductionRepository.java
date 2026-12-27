package com.dramatime.backend.production;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductionRepository
        extends JpaRepository<Production, UUID> {

    @Query("""
        SELECT p
        FROM Production p
        WHERE LOWER(p.originalTitle) LIKE LOWER(CONCAT('%', :search, '%'))
        """)
    Page<Production> searchByTitle(
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
        SELECT p
        FROM Production p
        WHERE (:type IS NULL OR p.type = :type)
        AND (:status IS NULL OR p.status = :status)
        AND (:countryCode IS NULL OR p.countryCode = :countryCode)
        """)
    Page<Production> filterProductions(
            @Param("type") ProductionType type,
            @Param("status") ProductionStatus status,
            @Param("countryCode") String countryCode,
            Pageable pageable
    );

}