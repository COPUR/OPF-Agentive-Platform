package com.xbank.opf.party.infrastructure.adapter.out.persistence;

import com.xbank.opf.party.domain.model.ConsentDocument;
import com.xbank.opf.party.domain.port.out.ConsentRepositoryPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ConsentRepositoryAdapter implements ConsentRepositoryPort {

    private final ConsentMongoRepository consentMongoRepository;

    public ConsentRepositoryAdapter(ConsentMongoRepository consentMongoRepository) {
        this.consentMongoRepository = Objects.requireNonNull(consentMongoRepository, "consentMongoRepository must not be null");
    }

    @Override
    public ConsentDocument save(ConsentDocument consent) {
        return consentMongoRepository.save(consent);
    }

    @Override
    public Optional<ConsentDocument> findById(String consentId) {
        return consentMongoRepository.findById(consentId);
    }

    @Override
    public List<ConsentDocument> findByPartyId(String partyId) {
        return consentMongoRepository.findByPartyId(partyId);
    }
}
