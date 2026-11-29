package com.xbank.opf.party.domain.port.out;

import com.xbank.opf.party.domain.model.PartyProfileDocument;

import java.util.Optional;

public interface PartyDataPort {

    Optional<PartyProfileDocument> findById(String id);

    Optional<PartyProfileDocument> findByNationalId(String nationalId);

    PartyProfileDocument save(PartyProfileDocument profile);
}
