package com.xbank.opf.mediator.application.service;

import com.xbank.opf.mediator.domain.model.OutboxEvent;
import com.xbank.opf.mediator.domain.model.OutboxStatus;
import com.xbank.opf.mediator.domain.model.PaymentCommand;
import com.xbank.opf.mediator.domain.port.out.OutboxPublisherPort;
import com.xbank.opf.mediator.domain.port.out.OutboxRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service executing idempotent payment commands with transactional outbox
 * persistence and resilient relay publishing.
 */
@Service
public class PaymentCommandService {

    private static final String AGGREGATE_TYPE_PAYMENT = "PAYMENT";
    private static final String EVENT_TYPE_PAYMENT_INITIATED = "PaymentCommandAccepted";

    private final OutboxRepositoryPort outboxRepository;
    private final OutboxPublisherPort outboxPublisher;
    private final Clock clock;

    @Autowired
    public PaymentCommandService(
            OutboxRepositoryPort outboxRepository,
            OutboxPublisherPort outboxPublisher
    ) {
        this(outboxRepository, outboxPublisher, Clock.systemUTC());
    }

    public PaymentCommandService(
            OutboxRepositoryPort outboxRepository,
            OutboxPublisherPort outboxPublisher,
            Clock clock
    ) {
        this.outboxRepository = Objects.requireNonNull(outboxRepository, "outboxRepository must not be null");
        this.outboxPublisher = Objects.requireNonNull(outboxPublisher, "outboxPublisher must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Idempotently persists a payment command into the transactional outbox.
     * Replaying an identical {@code idempotencyKey} returns the existing event without duplication.
     */
    @Transactional
    public OutboxEvent submitPayment(PaymentCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        Optional<OutboxEvent> existing = outboxRepository.findByIdempotencyKey(command.idempotencyKey());
        if (existing.isPresent()) {
            return existing.get();
        }

        String paymentId = "pay-" + UUID.randomUUID();
        String eventId = "evt-" + UUID.randomUUID();
        String payload = serializePayload(paymentId, command);

        OutboxEvent event = new OutboxEvent(
                eventId,
                command.idempotencyKey(),
                AGGREGATE_TYPE_PAYMENT,
                paymentId,
                EVENT_TYPE_PAYMENT_INITIATED,
                payload,
                clock.instant()
        );
        return outboxRepository.save(event);
    }

    /**
     * Publishes all PENDING outbox events via {@link OutboxPublisherPort}.
     * Failures mark individual events FAILED without blocking subsequent events.
     *
     * @return count of successfully published events
     */
    @Transactional
    public int publishPendingEvents() {
        List<OutboxEvent> pending = outboxRepository.findByStatus(OutboxStatus.PENDING);
        int publishedCount = 0;
        for (OutboxEvent event : pending) {
            try {
                outboxPublisher.publish(event);
                event.markPublished(clock.instant());
                publishedCount++;
            } catch (RuntimeException ex) {
                event.markFailed();
            }
            outboxRepository.save(event);
        }
        return publishedCount;
    }

    private String serializePayload(String paymentId, PaymentCommand command) {
        return "{\"paymentId\":\"" + escapeJson(paymentId)
                + "\",\"idempotencyKey\":\"" + escapeJson(command.idempotencyKey())
                + "\",\"sourceAccountId\":\"" + escapeJson(command.sourceAccountId())
                + "\",\"destinationIban\":\"" + escapeJson(command.destinationIban())
                + "\",\"amount\":\"" + command.amount().toPlainString()
                + "\",\"currency\":\"" + escapeJson(command.currency())
                + "\",\"consentId\":\"" + escapeJson(command.consentId()) + "\"}";
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
