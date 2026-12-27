package com.dramatime.backend.production;

import org.springframework.transaction.annotation.Transactional;
import com.dramatime.backend.production.dto.ProductionCreateRequest;
import com.dramatime.backend.production.dto.ProductionResponse;
import org.springframework.stereotype.Service;
import com.dramatime.backend.production.dto.ProductionUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

@Service
@Transactional
public class ProductionService {

    private final ProductionRepository productionRepository;

    public ProductionService(ProductionRepository productionRepository) {
        this.productionRepository = productionRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProductionResponse> getAllProductions(Pageable pageable) {
        return productionRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductionResponse> searchProductions(
            String search,
            Pageable pageable) {

        return productionRepository.searchByTitle(search, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductionResponse> filterProductions(
            ProductionType type,
            ProductionStatus status,
            String countryCode,
            Pageable pageable) {

        String normalizedCountryCode = countryCode == null
                ? null
                : countryCode.trim().toUpperCase();

        return productionRepository.filterProductions(
                        type, status, normalizedCountryCode, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductionResponse getProductionById(UUID id) {
        Production production = productionRepository.findById(id)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with ID: " + id
                ));

        return toResponse(production);
    }

    public ProductionResponse createProduction(ProductionCreateRequest request) {

        Production production = new Production();

        production.setType(request.type());
        production.setStatus(request.status());
        production.setOriginalTitle(request.originalTitle());
        production.setReleaseDate(request.releaseDate());
        production.setEndDate(request.endDate());
        production.setPosterUrl(request.posterUrl());
        production.setBackdropUrl(request.backdropUrl());
        production.setOriginalLanguage(request.originalLanguage());
        production.setCountryCode(request.countryCode());

        Production savedProduction = productionRepository.save(production);

        return toResponse(savedProduction);
    }

    public ProductionResponse updateProduction(
            UUID id,
            ProductionUpdateRequest request) {

        Production production = productionRepository.findById(id)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with ID: " + id
                ));

        production.setType(request.type());
        production.setStatus(request.status());
        production.setOriginalTitle(request.originalTitle());
        production.setReleaseDate(request.releaseDate());
        production.setEndDate(request.endDate());
        production.setPosterUrl(request.posterUrl());
        production.setBackdropUrl(request.backdropUrl());
        production.setOriginalLanguage(request.originalLanguage());
        production.setCountryCode(request.countryCode());

        Production updatedProduction = productionRepository.save(production);

        return toResponse(updatedProduction);
    }

    public void deleteProduction(UUID id) {

        Production production = productionRepository.findById(id)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with ID: " + id
                ));

        productionRepository.delete(production);
    }

    private ProductionResponse toResponse(Production production) {
        return new ProductionResponse(
                production.getId(),
                production.getType(),
                production.getStatus(),
                production.getOriginalTitle(),
                production.getReleaseDate(),
                production.getEndDate(),
                production.getPosterUrl(),
                production.getBackdropUrl(),
                production.getOriginalLanguage(),
                production.getCountryCode()
        );
    }

}