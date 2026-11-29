package com.xbank.opf.mediator.application.service;

import com.xbank.opf.mediator.domain.model.OutboxEvent;
import com.xbank.opf.mediator.domain.model.OutboxStatus;
import com.xbank.opf.mediator.domain.model.PaymentCommand;
import com.xbank.opf.mediator.domain.port.out.OutboxPublisherPort;
import com.xbank.opf.mediator.domain.port.out.OutboxRepositoryPort;
import com.xbank.opf.mediator.infrastructure.adapter.out.kafka.KafkaOutboxPublisherAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentCommandServiceTest {

    private InMemoryOutboxRepository repository;
    private OutboxPublisherPort publisher;
    private Clock fixedClock;
    private PaymentCommandService service;

    @BeforeEach
    public void setUp() {
        repository = new InMemoryOutboxRepository();
        publisher = Mockito.mock(OutboxPublisherPort.class);
        fixedClock = Clock.fixed(Instant.parse("2026-06-01T12:00:00Z"), ZoneOffset.UTC);
        service = new PaymentCommandService(repository, publisher, fixedClock);
    }

    @Test
    public void testSubmitPaymentPersistsPendingOutboxEvent() {
        PaymentCommand command = new PaymentCommand(
                "idem-001", "ACCT-10001", "AE070331234567890123456",
                new BigDecimal("1500.25"), "aed", "c-consent-01");

        OutboxEvent event = service.submitPayment(command);

        assertNotNull(event.getEventId());
        assertEquals("idem-001", event.getIdempotencyKey());
        assertEquals("PAYMENT", event.getAggregateType());
        assertEquals("PaymentCommandAccepted", event.getEventType());
        assertEquals(OutboxStatus.PENDING, event.getStatus());
        assertTrue(event.getPayload().contains("\"amount\":\"1500.25\""));
        assertTrue(event.getPayload().contains("\"currency\":\"AED\""));
        assertEquals(1, repository.size());
    }

    @Test
    public void testSubmitPaymentIsIdempotentByIdempotencyKey() {
        PaymentCommand command = new PaymentCommand(
                "idem-dup-1", "ACCT-10001", "AE070331234567890123456",
                new BigDecimal("250.00"), "AED", "c-consent-02");

        OutboxEvent first = service.submitPayment(command);
        OutboxEvent replay = service.submitPayment(command);

        assertEquals(first.getEventId(), replay.getEventId());
        assertEquals(first.getAggregateId(), replay.getAggregateId());
        assertEquals(1, repository.size());
    }

    @Test
    public void testPublishPendingEventsMarksPublishedAndIsolatesFailures() {
        OutboxEvent first = service.submitPayment(new PaymentCommand(
                "idem-pub-1", "ACCT-1", "AE070331234567890123456",
                new BigDecimal("100.00"), "AED", "c-1"));
        OutboxEvent second = service.submitPayment(new PaymentCommand(
                "idem-pub-2", "ACCT-2", "AE070331234567890123456",
                new BigDecimal("200.00"), "AED", "c-2"));

        Mockito.doThrow(new RuntimeException("Kafka broker unavailable")).when(publisher).publish(first);

        int published = service.publishPendingEvents();

        assertEquals(1, published);
        assertEquals(OutboxStatus.FAILED, repository.findByIdempotencyKey("idem-pub-1").orElseThrow().getStatus());
        assertEquals(1, repository.findByIdempotencyKey("idem-pub-1").orElseThrow().getRetryCount());

        OutboxEvent secondUpdated = repository.findByIdempotencyKey("idem-pub-2").orElseThrow();
        assertEquals(OutboxStatus.PUBLISHED, secondUpdated.getStatus());
        assertEquals(fixedClock.instant(), secondUpdated.getPublishedAt());
        Mockito.verify(publisher).publish(second);
    }

    @Test
    public void testPaymentCommandRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> new PaymentCommand(
                " ", "ACCT-1", "AE070331234567890123456", BigDecimal.TEN, "AED", "c-1"));
        assertThrows(IllegalArgumentException.class, () -> new PaymentCommand(
                "idem-1", "ACCT-1", "AE070331234567890123456", BigDecimal.ZERO, "AED", "c-1"));
        assertThrows(IllegalArgumentException.class, () -> new PaymentCommand(
                "idem-1", "ACCT-1", "AE070331234567890123456", new BigDecimal("-5"), "AED", "c-1"));
        assertThrows(IllegalArgumentException.class, () -> new PaymentCommand(
                "idem-1", "ACCT-1", "AE070331234567890123456", BigDecimal.TEN, "DIRHAM", "c-1"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testKafkaOutboxPublisherAdapterSendsEventKeyedByAggregateId() {
        KafkaTemplate<String, String> kafkaTemplate = Mockito.mock(KafkaTemplate.class);
        KafkaOutboxPublisherAdapter adapter = new KafkaOutboxPublisherAdapter(kafkaTemplate, "opf.payment.outbox");

        OutboxEvent event = new OutboxEvent(
                "evt-1", "idem-1", "PAYMENT", "pay-1", "PaymentCommandAccepted", "{\"ok\":true}", fixedClock.instant());
        adapter.publish(event);

        Mockito.verify(kafkaTemplate).send("opf.payment.outbox", "pay-1", "{\"ok\":true}");
    }

    private static class InMemoryOutboxRepository implements OutboxRepositoryPort {
        private final Map<String, OutboxEvent> byIdempotencyKey = new LinkedHashMap<>();

        @Override
        public OutboxEvent save(OutboxEvent event) {
            byIdempotencyKey.put(event.getIdempotencyKey(), event);
            return event;
        }

        @Override
        public Optional<OutboxEvent> findByIdempotencyKey(String idempotencyKey) {
            return Optional.ofNullable(byIdempotencyKey.get(idempotencyKey));
        }

        @Override
        public List<OutboxEvent> findByStatus(OutboxStatus status) {
            return byIdempotencyKey.values().stream()
                    .filter(e -> e.getStatus() == status)
                    .toList();
        }

        int size() {
            return byIdempotencyKey.size();
        }
    }
}
