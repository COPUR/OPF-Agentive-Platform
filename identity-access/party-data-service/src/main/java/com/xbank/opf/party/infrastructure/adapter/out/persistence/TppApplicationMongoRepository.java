package com.xbank.opf.party.infrastructure.adapter.out.persistence;

import com.xbank.opf.party.domain.model.TppApplicationDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TppApplicationMongoRepository extends MongoRepository<TppApplicationDocument, String> {

    Optional<TppApplicationDocument> findByTppName(String tppName);
}
