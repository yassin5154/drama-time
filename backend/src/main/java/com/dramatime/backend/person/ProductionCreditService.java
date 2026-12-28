
package com.dramatime.backend.person;

import com.dramatime.backend.person.dto.ProductionCreditRequest;
import com.dramatime.backend.person.dto.ProductionCreditResponse;
import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.production.ProductionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductionCreditService {

    private final ProductionCreditRepository creditRepository;
    private final PersonRepository personRepository;
    private final ProductionRepository productionRepository;

    public ProductionCreditService(
            ProductionCreditRepository creditRepository,
            PersonRepository personRepository,
            ProductionRepository productionRepository
    ) {
        this.creditRepository = creditRepository;
        this.personRepository = personRepository;
        this.productionRepository = productionRepository;
    }

    public ProductionCreditResponse addCredit(
            UUID personId,
            ProductionCreditRequest request
    ) {
        Person person = personRepository.findById(personId)
                .filter(Person::isActive)
                .orElseThrow(() -> new PersonNotFoundException(
                        "Person not found with ID: " + personId
                ));

        Production production = productionRepository.findById(request.productionId())
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with ID: " + request.productionId()
                ));

        ProductionCredit credit = new ProductionCredit();
        credit.setPerson(person);
        credit.setProduction(production);
        credit.setCreditType(request.creditType());
        credit.setCharacterName(request.characterName());
        credit.setDisplayOrder(request.displayOrder());

        return toResponse(creditRepository.save(credit));
    }

    @Transactional(readOnly = true)
    public List<ProductionCreditResponse> getCreditsByPerson(UUID personId) {

        personRepository.findById(personId)
                .filter(Person::isActive)
                .orElseThrow(() -> new PersonNotFoundException(
                        "Person not found with ID: " + personId
                ));

        return creditRepository.findByPersonId(personId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductionCreditResponse> getCreditsByProduction(UUID productionId) {

        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with ID: " + productionId
            );
        }

        return creditRepository
                .findByProductionIdOrderByDisplayOrderAscIdAsc(productionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void deleteCredit(UUID personId, UUID creditId) {

        personRepository.findById(personId)
                .filter(Person::isActive)
                .orElseThrow(() -> new PersonNotFoundException(
                        "Person not found with ID: " + personId
                ));

        ProductionCredit credit = creditRepository
                .findByIdAndPersonId(creditId, personId)
                .orElseThrow(() -> new ProductionCreditNotFoundException(
                        "Credit not found with ID: " + creditId
                                + " for person ID: " + personId
                ));

        creditRepository.delete(credit);
    }

    private ProductionCreditResponse toResponse(ProductionCredit credit) {
        return new ProductionCreditResponse(
                credit.getId(),
                credit.getProduction().getId(),
                credit.getProduction().getOriginalTitle(),
                credit.getCreditType(),
                credit.getCharacterName(),
                credit.getDisplayOrder()
        );
    }
}
