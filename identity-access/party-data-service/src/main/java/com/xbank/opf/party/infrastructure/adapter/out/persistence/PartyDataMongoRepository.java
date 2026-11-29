package com.xbank.opf.party.infrastructure.adapter.out.persistence;

import com.xbank.opf.party.domain.model.PartyProfileDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PartyDataMongoRepository extends MongoRepository<PartyProfileDocument, String> {

    Optional<PartyProfileDocument> findByNationalId(String nationalId);
}
