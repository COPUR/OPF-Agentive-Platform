package com.xbank.opf.mediator.infrastructure.adapter.out.kafka;

import com.xbank.opf.mediator.domain.model.OutboxEvent;
import com.xbank.opf.mediator.domain.port.out.OutboxPublisherPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class KafkaOutboxPublisherAdapter implements OutboxPublisherPort {

    public static final String DEFAULT_TOPIC = "opf.payment.outbox";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    public KafkaOutboxPublisherAdapter(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${opf.mediator.outbox-topic:" + DEFAULT_TOPIC + "}") String topic
    ) {
        this.kafkaTemplate = Objects.requireNonNull(kafkaTemplate, "kafkaTemplate must not be null");
        this.topic = (topic == null || topic.isBlank()) ? DEFAULT_TOPIC : topic;
    }

    @Override
    public void publish(OutboxEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        kafkaTemplate.send(topic, event.getAggregateId(), event.getPayload());
    }
}
