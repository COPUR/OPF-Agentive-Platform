package com.xbank.opf.party.infrastructure.adapter.out.persistence;

import com.xbank.opf.party.domain.model.PartyProfileDocument;
import com.xbank.opf.party.domain.port.out.PartyDataPort;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.Optional;

@Repository
public class PartyDataRepositoryAdapter implements PartyDataPort {

    private final PartyDataMongoRepository mongoRepository;

    public PartyDataRepositoryAdapter(PartyDataMongoRepository mongoRepository) {
        this.mongoRepository = Objects.requireNonNull(mongoRepository, "mongoRepository must not be null");
    }

    @Override
    public Optional<PartyProfileDocument> findById(String id) {
        return mongoRepository.findById(id);
    }

    @Override
    public Optional<PartyProfileDocument> findByNationalId(String nationalId) {
        return mongoRepository.findByNationalId(nationalId);
    }

    @Override
    public PartyProfileDocument save(PartyProfileDocument profile) {
        return mongoRepository.save(profile);
    }
}
