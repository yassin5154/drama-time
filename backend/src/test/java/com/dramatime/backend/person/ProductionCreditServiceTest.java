package com.dramatime.backend.person;

import com.dramatime.backend.production.ProductionRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

import static org.mockito.Mockito.*;
import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.person.dto.ProductionCreditRequest;
import com.dramatime.backend.person.dto.ProductionCreditResponse;
import com.dramatime.backend.production.Production;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ProductionCreditServiceTest {

    @Mock
    private ProductionCreditRepository creditRepository;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private ProductionRepository productionRepository;

    @InjectMocks
    private ProductionCreditService creditService;

    @Test
    void addCredit_shouldCreateAndReturnProductionCredit() {
        // Arrange
        UUID personId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        Production production = Mockito.mock(Production.class);

        when(production.getId()).thenReturn(productionId);
        when(production.getOriginalTitle()).thenReturn("Test Drama");

        ProductionCreditRequest request = new ProductionCreditRequest(
                productionId,
                CreditType.MAIN_ROLE,
                "Ali",
                1
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(creditRepository.save(any(ProductionCredit.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductionCreditResponse result =
                creditService.addCredit(personId, request);

        // Assert
        assertEquals(productionId, result.productionId());
        assertEquals("Test Drama", result.productionTitle());
        assertEquals(CreditType.MAIN_ROLE, result.creditType());
        assertEquals("Ali", result.characterName());
        assertEquals(1, result.displayOrder());

        verify(personRepository).findById(personId);
        verify(productionRepository).findById(productionId);
        verify(creditRepository).save(any(ProductionCredit.class));
    }

    @Test
    void addCredit_shouldThrowExceptionWhenPersonIsInactive() {
        // Arrange
        UUID personId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Inactive Actor");
        person.setActive(false);

        ProductionCreditRequest request = new ProductionCreditRequest(
                productionId,
                CreditType.MAIN_ROLE,
                "Ali",
                1
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act & Assert
        assertThrows(
                PersonNotFoundException.class,
                () -> creditService.addCredit(personId, request)
        );

        verify(personRepository).findById(personId);
        verify(productionRepository, never()).findById(any(UUID.class));
        verify(creditRepository, never()).save(any(ProductionCredit.class));
    }

    @Test
    void addCredit_shouldThrowExceptionWhenProductionDoesNotExist() {
        // Arrange
        UUID personId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        ProductionCreditRequest request = new ProductionCreditRequest(
                productionId,
                CreditType.MAIN_ROLE,
                "Ali",
                1
        );

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ProductionNotFoundException.class,
                () -> creditService.addCredit(personId, request)
        );

        verify(personRepository).findById(personId);
        verify(productionRepository).findById(productionId);
        verify(creditRepository, never()).save(any(ProductionCredit.class));
    }

    @Test
    void getCreditsByPerson_shouldReturnPersonCredits() {
        // Arrange
        UUID personId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        Production production = Mockito.mock(Production.class);

        when(production.getId()).thenReturn(productionId);
        when(production.getOriginalTitle()).thenReturn("Test Drama");

        ProductionCredit credit = new ProductionCredit();
        credit.setPerson(person);
        credit.setProduction(production);
        credit.setCreditType(CreditType.MAIN_ROLE);
        credit.setCharacterName("Ali");
        credit.setDisplayOrder(1);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(creditRepository.findByPersonId(personId))
                .thenReturn(List.of(credit));

        // Act
        List<ProductionCreditResponse> result =
                creditService.getCreditsByPerson(personId);

        // Assert
        assertEquals(1, result.size());
        assertEquals(productionId, result.get(0).productionId());
        assertEquals("Test Drama", result.get(0).productionTitle());
        assertEquals(CreditType.MAIN_ROLE, result.get(0).creditType());
        assertEquals("Ali", result.get(0).characterName());

        verify(personRepository).findById(personId);
        verify(creditRepository).findByPersonId(personId);
    }

    @Test
    void getCreditsByPerson_shouldThrowExceptionWhenPersonIsInactive() {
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
                () -> creditService.getCreditsByPerson(personId)
        );

        verify(personRepository).findById(personId);
        verify(creditRepository, never()).findByPersonId(any(UUID.class));
    }

    @Test
    void getCreditsByProduction_shouldReturnCreditsInDisplayOrder() {
        // Arrange
        UUID productionId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");

        Production production = Mockito.mock(Production.class);

        when(production.getId()).thenReturn(productionId);
        when(production.getOriginalTitle()).thenReturn("Test Drama");

        ProductionCredit credit = new ProductionCredit();
        credit.setPerson(person);
        credit.setProduction(production);
        credit.setCreditType(CreditType.MAIN_ROLE);
        credit.setCharacterName("Ali");
        credit.setDisplayOrder(1);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(creditRepository.findByProductionIdOrderByDisplayOrderAscIdAsc(productionId))
                .thenReturn(List.of(credit));

        // Act
        List<ProductionCreditResponse> result =
                creditService.getCreditsByProduction(productionId);

        // Assert
        assertEquals(1, result.size());
        assertEquals(productionId, result.get(0).productionId());
        assertEquals("Test Drama", result.get(0).productionTitle());
        assertEquals("Ali", result.get(0).characterName());

        verify(productionRepository).existsById(productionId);
        verify(creditRepository)
                .findByProductionIdOrderByDisplayOrderAscIdAsc(productionId);
    }

    @Test
    void getCreditsByProduction_shouldThrowExceptionWhenProductionDoesNotExist() {
        // Arrange
        UUID productionId = UUID.randomUUID();

        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        // Act & Assert
        assertThrows(
                ProductionNotFoundException.class,
                () -> creditService.getCreditsByProduction(productionId)
        );

        verify(productionRepository).existsById(productionId);
        verify(creditRepository, never())
                .findByProductionIdOrderByDisplayOrderAscIdAsc(any(UUID.class));
    }

    @Test
    void deleteCredit_shouldDeleteCreditBelongingToPerson() {
        // Arrange
        UUID personId = UUID.randomUUID();
        UUID creditId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        ProductionCredit credit = new ProductionCredit();
        credit.setPerson(person);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(creditRepository.findByIdAndPersonId(creditId, personId))
                .thenReturn(Optional.of(credit));

        // Act
        creditService.deleteCredit(personId, creditId);

        // Assert
        verify(personRepository).findById(personId);
        verify(creditRepository).findByIdAndPersonId(creditId, personId);
        verify(creditRepository).delete(credit);
    }

    @Test
    void deleteCredit_shouldThrowExceptionWhenCreditDoesNotBelongToPerson() {
        // Arrange
        UUID personId = UUID.randomUUID();
        UUID creditId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Test Actor");
        person.setActive(true);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        when(creditRepository.findByIdAndPersonId(creditId, personId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ProductionCreditNotFoundException.class,
                () -> creditService.deleteCredit(personId, creditId)
        );

        verify(personRepository).findById(personId);
        verify(creditRepository).findByIdAndPersonId(creditId, personId);
        verify(creditRepository, never()).delete(any(ProductionCredit.class));
    }

    @Test
    void deleteCredit_shouldThrowExceptionWhenPersonIsInactive() {
        // Arrange
        UUID personId = UUID.randomUUID();
        UUID creditId = UUID.randomUUID();

        Person person = new Person();
        person.setOriginalName("Inactive Actor");
        person.setActive(false);

        when(personRepository.findById(personId))
                .thenReturn(Optional.of(person));

        // Act & Assert
        assertThrows(
                PersonNotFoundException.class,
                () -> creditService.deleteCredit(personId, creditId)
        );

        verify(personRepository).findById(personId);
        verify(creditRepository, never())
                .findByIdAndPersonId(any(UUID.class), any(UUID.class));
        verify(creditRepository, never()).delete(any(ProductionCredit.class));
    }
}