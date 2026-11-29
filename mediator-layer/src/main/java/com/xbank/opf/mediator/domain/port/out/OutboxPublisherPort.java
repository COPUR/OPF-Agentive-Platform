package com.xbank.opf.mediator.domain.port.out;

import com.xbank.opf.mediator.domain.model.OutboxEvent;

/**
 * Outbound port responsible for publishing outbox events to the messaging backbone (e.g., Kafka).
 */
public interface OutboxPublisherPort {

    void publish(OutboxEvent event);
}
