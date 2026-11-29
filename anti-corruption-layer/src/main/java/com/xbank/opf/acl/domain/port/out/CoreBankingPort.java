package com.xbank.opf.acl.domain.port.out;

import com.xbank.opf.acl.domain.model.CoreBankingRequest;
import com.xbank.opf.acl.domain.model.CoreBankingResponse;

/**
 * Outbound hexagonal port abstracting legacy core-banking systems (Finacle, FinOne).
 */
public interface CoreBankingPort {

    CoreBankingResponse execute(CoreBankingRequest request);
}
