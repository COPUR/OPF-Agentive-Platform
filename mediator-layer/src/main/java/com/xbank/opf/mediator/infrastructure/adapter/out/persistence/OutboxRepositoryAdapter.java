package com.xbank.opf.mediator.infrastructure.adapter.out.persistence;

import com.xbank.opf.mediator.domain.model.OutboxEvent;
import com.xbank.opf.mediator.domain.model.OutboxStatus;
import com.xbank.opf.mediator.domain.port.out.OutboxRepositoryPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class OutboxRepositoryAdapter implements OutboxRepositoryPort {

    private final OutboxEventJpaRepository jpaRepository;

    public OutboxRepositoryAdapter(OutboxEventJpaRepository jpaRepository) {
        this.jpaRepository = Objects.requireNonNull(jpaRepository, "jpaRepository must not be null");
    }

    @Override
    public OutboxEvent save(OutboxEvent event) {
        return jpaRepository.save(event);
    }

    @Override
    public Optional<OutboxEvent> findByIdempotencyKey(String idempotencyKey) {
        return jpaRepository.findByIdempotencyKey(idempotencyKey);
    }

    @Override
    public List<OutboxEvent> findByStatus(OutboxStatus status) {
        return jpaRepository.findByStatusOrderByCreatedAtAsc(status);
    }
}
