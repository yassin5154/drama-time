
package com.dramatime.backend.production;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import com.dramatime.backend.production.dto.ProductionTranslationRequest;
import com.dramatime.backend.production.dto.ProductionTranslationResponse;

import java.util.UUID;

import java.util.List;

@Service
@Transactional
public class ProductionTranslationService {

    private final ProductionRepository productionRepository;
    private final ProductionTranslationRepository translationRepository;

    public ProductionTranslationService(
            ProductionRepository productionRepository,
            ProductionTranslationRepository translationRepository
    ) {
        this.productionRepository = productionRepository;
        this.translationRepository = translationRepository;
    }


    public ProductionTranslationResponse createTranslation(
            UUID productionId,
            ProductionTranslationRequest request
    ) {
        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with id: " + productionId
                ));

        if (translationRepository.existsByProduction_IdAndLanguageCode(
                productionId,
                request.languageCode()
        )) {
            throw new IllegalArgumentException(
                    "Translation already exists for language: " + request.languageCode()
            );
        }

        ProductionTranslation translation = new ProductionTranslation();
        translation.setProduction(production);
        translation.setLanguageCode(request.languageCode());
        translation.setTitle(request.title());
        translation.setDescription(request.description());

        ProductionTranslation savedTranslation =
                translationRepository.save(translation);

        return mapToResponse(savedTranslation);
    }


    private ProductionTranslationResponse mapToResponse(
            ProductionTranslation translation
    ) {
        return new ProductionTranslationResponse(
                translation.getId(),
                translation.getProduction().getId(),
                translation.getLanguageCode(),
                translation.getTitle(),
                translation.getDescription(),
                translation.getCreatedAt(),
                translation.getUpdatedAt()
        );
    }


    @Transactional(readOnly = true)
    public List<ProductionTranslationResponse> getTranslations(UUID productionId) {

        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with id: " + productionId
            );
        }

        return translationRepository
                .findByProduction_IdOrderByLanguageCodeAsc(productionId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductionTranslationResponse getTranslation(
            UUID productionId,
            String languageCode
    ) {
        return translationRepository
                .findByProduction_IdAndLanguageCode(productionId, languageCode)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ProductionTranslationNotFoundException(
                        "Translation not found for production: "
                                + productionId
                                + " and language: "
                                + languageCode
                ));
    }

    public ProductionTranslationResponse updateTranslation(
            UUID productionId,
            String languageCode,
            ProductionTranslationRequest request
    ) {
        ProductionTranslation translation = translationRepository
                .findByProduction_IdAndLanguageCode(productionId, languageCode)
                .orElseThrow(() -> new ProductionTranslationNotFoundException(
                        "Translation not found for production: "
                                + productionId
                                + " and language: "
                                + languageCode
                ));

        if (!languageCode.equals(request.languageCode())) {
            throw new IllegalArgumentException(
                    "Language code in the request must match the URL language code"
            );
        }

        translation.setTitle(request.title());
        translation.setDescription(request.description());

        return mapToResponse(translationRepository.save(translation));
    }

    public void deleteTranslation(UUID productionId, String languageCode) {

        ProductionTranslation translation = translationRepository
                .findByProduction_IdAndLanguageCode(productionId, languageCode)
                .orElseThrow(() -> new ProductionTranslationNotFoundException(
                        "Translation not found for production: "
                                + productionId
                                + " and language: "
                                + languageCode
                ));

        translationRepository.delete(translation);
    }

}
