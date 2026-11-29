package com.xbank.opf.party.infrastructure.adapter.out.persistence;

import com.xbank.opf.party.domain.model.ConsentDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsentMongoRepository extends MongoRepository<ConsentDocument, String> {

    List<ConsentDocument> findByPartyId(String partyId);
}
