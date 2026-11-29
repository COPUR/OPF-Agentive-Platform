package com.xbank.opf.mediator.infrastructure.adapter.out.persistence;

import com.xbank.opf.mediator.domain.model.OutboxEvent;
import com.xbank.opf.mediator.domain.model.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OutboxEventJpaRepository extends JpaRepository<OutboxEvent, String> {

    Optional<OutboxEvent> findByIdempotencyKey(String idempotencyKey);

    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
