package com.dramatime.backend.production;

import com.dramatime.backend.production.dto.ProductionResponse;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dramatime.backend.production.dto.ProductionUpdateRequest;
import com.dramatime.backend.production.dto.ProductionCreateRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dramatime.backend.person.ProductionCreditService;
import com.dramatime.backend.person.dto.ProductionCreditResponse;

import java.util.List;

import com.dramatime.backend.production.dto.ProductionTranslationRequest;
import com.dramatime.backend.production.dto.ProductionTranslationResponse;


@RestController
@RequestMapping("/api/v1/productions")
public class ProductionController {

    private final ProductionService productionService;

    private final ProductionCreditService productionCreditService;

    private final ProductionTranslationService productionTranslationService;


    public ProductionController(
            ProductionService productionService,
            ProductionCreditService productionCreditService, ProductionTranslationService productionTranslationService) {

        this.productionService = productionService;
        this.productionCreditService = productionCreditService;
        this.productionTranslationService = productionTranslationService;

    }

    @GetMapping
    public Page<ProductionResponse> getAllProductions(Pageable pageable) {
        return productionService.getAllProductions(pageable);
    }

    @GetMapping("/search")
    public Page<ProductionResponse> searchProductions(
            @RequestParam @jakarta.validation.constraints.NotBlank String query,
            Pageable pageable) {

        return productionService.searchProductions(query, pageable);
    }

    @GetMapping("/filter")
    public Page<ProductionResponse> filterProductions(
            @RequestParam(required = false) ProductionType type,
            @RequestParam(required = false) ProductionStatus status,
            @RequestParam(required = false)
            @jakarta.validation.constraints.Pattern(regexp = "^[A-Za-z]{2}$")
            String countryCode,
            Pageable pageable) {

        return productionService.filterProductions(
                type, status, countryCode, pageable);
    }

    @GetMapping("/{id}")
    public ProductionResponse getProductionById(@PathVariable UUID id) {
        return productionService.getProductionById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionResponse createProduction(
            @Valid @RequestBody ProductionCreateRequest request) {

        return productionService.createProduction(request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductionResponse updateProduction(
            @PathVariable UUID id,
            @Valid @RequestBody ProductionUpdateRequest request) {

        return productionService.updateProduction(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduction(@PathVariable UUID id) {
        productionService.deleteProduction(id);
    }

    @GetMapping("/{id}/credits")
    public List<ProductionCreditResponse> getProductionCredits(
            @PathVariable UUID id) {

        return productionCreditService.getCreditsByProduction(id);
    }

    @PostMapping("/{id}/translations")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionTranslationResponse createProductionTranslation(
            @PathVariable UUID id,
            @Valid @RequestBody ProductionTranslationRequest request
    ) {
        return productionTranslationService.createTranslation(id, request);
    }

    @GetMapping("/{id}/translations")
    public List<ProductionTranslationResponse> getProductionTranslations(
            @PathVariable UUID id
    ) {
        return productionTranslationService.getTranslations(id);
    }

    @GetMapping("/{id}/translations/{languageCode}")
    public ProductionTranslationResponse getProductionTranslation(
            @PathVariable UUID id,
            @PathVariable String languageCode
    ) {
        return productionTranslationService.getTranslation(id, languageCode);
    }

    @PutMapping("/{id}/translations/{languageCode}")
    public ProductionTranslationResponse updateProductionTranslation(
            @PathVariable UUID id,
            @PathVariable String languageCode,
            @Valid @RequestBody ProductionTranslationRequest request
    ) {
        return productionTranslationService.updateTranslation(
                id, languageCode, request
        );
    }

    @DeleteMapping("/{id}/translations/{languageCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProductionTranslation(
            @PathVariable UUID id,
            @PathVariable String languageCode
    ) {
        productionTranslationService.deleteTranslation(id, languageCode);
    }


}