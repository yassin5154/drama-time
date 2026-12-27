package com.dramatime.backend.production;

import com.dramatime.backend.production.dto.ProductionCreateRequest;
import com.dramatime.backend.production.dto.ProductionUpdateRequest;
import com.dramatime.backend.production.dto.ProductionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.mockito.ArgumentMatchers.eq;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductionServiceTest {

    @Mock
    private ProductionRepository productionRepository;

    @InjectMocks
    private ProductionService productionService;

    @BeforeEach
    void setUp() {
        // Mockito initializes the mock objects before each test.
    }

    @Test
    void createProduction_shouldReturnSavedProduction() {

        ProductionCreateRequest request = new ProductionCreateRequest(
                ProductionType.SERIES,
                ProductionStatus.UPCOMING,
                "Test Turkish Series",
                null,
                null,
                null,
                null,
                "tr",
                "TR"
        );

        when(productionRepository.save(any(Production.class)))
                .thenAnswer(invocation -> {
                    Production production = invocation.getArgument(0);
                    return production;
                });

        ProductionResponse response =
                productionService.createProduction(request);

        assertNotNull(response);
        assertEquals("Test Turkish Series", response.originalTitle());
        assertEquals(ProductionType.SERIES, response.type());
        assertEquals(ProductionStatus.UPCOMING, response.status());
        assertEquals("tr", response.originalLanguage());
        assertEquals("TR", response.countryCode());

        verify(productionRepository, times(1))
                .save(any(Production.class));
    }

    @Test
    void getProductionById_whenNotFound_shouldThrowException() {

        UUID id = UUID.randomUUID();

        when(productionRepository.findById(id))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                ProductionNotFoundException.class,
                () -> productionService.getProductionById(id)
        );

        verify(productionRepository, times(1)).findById(id);
    }

    @Test
    void updateProduction_shouldReturnUpdatedProduction() {

        UUID id = UUID.randomUUID();

        Production production = new Production();
        production.setType(ProductionType.SERIES);
        production.setStatus(ProductionStatus.UPCOMING);
        production.setOriginalTitle("Old Title");
        production.setOriginalLanguage("tr");
        production.setCountryCode("TR");

        ProductionUpdateRequest request = new ProductionUpdateRequest(
                ProductionType.SERIES,
                ProductionStatus.ONGOING,
                "Updated Turkish Series",
                null,
                null,
                null,
                null,
                "tr",
                "TR"
        );

        when(productionRepository.findById(id))
                .thenReturn(java.util.Optional.of(production));

        when(productionRepository.save(any(Production.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductionResponse response =
                productionService.updateProduction(id, request);

        assertNotNull(response);
        assertEquals("Updated Turkish Series", response.originalTitle());
        assertEquals(ProductionStatus.ONGOING, response.status());

        verify(productionRepository, times(1)).findById(id);
        verify(productionRepository, times(1)).save(any(Production.class));
    }

    @Test
    void deleteProduction_shouldDeleteExistingProduction() {

        UUID id = UUID.randomUUID();

        Production production = new Production();
        production.setType(ProductionType.SERIES);
        production.setStatus(ProductionStatus.UPCOMING);
        production.setOriginalTitle("Series To Delete");

        when(productionRepository.findById(id))
                .thenReturn(java.util.Optional.of(production));

        productionService.deleteProduction(id);

        verify(productionRepository, times(1)).findById(id);
        verify(productionRepository, times(1)).delete(production);
    }

    @Test
    void deleteProduction_whenNotFound_shouldThrowException() {

        UUID id = UUID.randomUUID();

        when(productionRepository.findById(id))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                ProductionNotFoundException.class,
                () -> productionService.deleteProduction(id)
        );

        verify(productionRepository, times(1)).findById(id);
        verify(productionRepository, never()).delete(any(Production.class));
    }

    @Test
    void filterProductions_shouldNormalizeCountryCode() {

        Pageable pageable = PageRequest.of(0, 10);

        when(productionRepository.filterProductions(
                eq(null),
                eq(null),
                eq("TR"),
                eq(pageable)
        )).thenReturn(Page.empty(pageable));

        productionService.filterProductions(
                null,
                null,
                " tr ",
                pageable
        );

        verify(productionRepository).filterProductions(
                null,
                null,
                "TR",
                pageable
        );
    }

    @Test
    void searchProductions_shouldReturnMatchingProductions() {

        Pageable pageable = PageRequest.of(0, 10);

        when(productionRepository.searchByTitle("esref", pageable))
                .thenReturn(Page.empty(pageable));

        Page<ProductionResponse> result =
                productionService.searchProductions("esref", pageable);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(productionRepository, times(1))
                .searchByTitle("esref", pageable);
    }

    @Test
    void filterProductions_shouldApplyAllFilters() {

        Pageable pageable = PageRequest.of(0, 10);

        when(productionRepository.filterProductions(
                ProductionType.SERIES,
                ProductionStatus.ONGOING,
                "TR",
                pageable
        )).thenReturn(Page.empty(pageable));

        Page<ProductionResponse> result =
                productionService.filterProductions(
                        ProductionType.SERIES,
                        ProductionStatus.ONGOING,
                        "TR",
                        pageable
                );

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(productionRepository, times(1)).filterProductions(
                ProductionType.SERIES,
                ProductionStatus.ONGOING,
                "TR",
                pageable
        );
    }

    @Test
    void getAllProductions_shouldReturnAllProductions() {

        Pageable pageable = PageRequest.of(0, 10);

        when(productionRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        Page<ProductionResponse> result =
                productionService.getAllProductions(pageable);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(productionRepository, times(1))
                .findAll(pageable);
    }
}