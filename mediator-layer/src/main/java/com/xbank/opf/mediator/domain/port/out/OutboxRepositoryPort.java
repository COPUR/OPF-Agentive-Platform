package com.xbank.opf.mediator.domain.port.out;

import com.xbank.opf.mediator.domain.model.OutboxEvent;
import com.xbank.opf.mediator.domain.model.OutboxStatus;

import java.util.List;
import java.util.Optional;

public interface OutboxRepositoryPort {

    OutboxEvent save(OutboxEvent event);

    Optional<OutboxEvent> findByIdempotencyKey(String idempotencyKey);

    List<OutboxEvent> findByStatus(OutboxStatus status);
}
