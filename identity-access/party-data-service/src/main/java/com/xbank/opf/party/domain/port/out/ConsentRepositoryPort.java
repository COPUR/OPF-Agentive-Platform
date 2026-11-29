package com.xbank.opf.party.domain.port.out;

import com.xbank.opf.party.domain.model.ConsentDocument;

import java.util.List;
import java.util.Optional;

public interface ConsentRepositoryPort {

    ConsentDocument save(ConsentDocument consent);

    Optional<ConsentDocument> findById(String consentId);

    List<ConsentDocument> findByPartyId(String partyId);
}
