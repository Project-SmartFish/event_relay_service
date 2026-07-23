package smartfish.relay_service.outbox.application.port.out.messaging;

import smartfish.relay_service.outbox.domain.model.OutboxEvent;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record IntegrationEventMessage(
        UUID eventId,
        String topic,
        String eventKey,
        String eventType,
        int schemaVersion,
        String payload,
        Instant occurredAt
) {
    public IntegrationEventMessage {
        Objects.requireNonNull(
                eventId,
                "eventId não deve ser nulo"
        );

        Objects.requireNonNull(
                topic,
                "topic não deve ser nulo"
        );

        Objects.requireNonNull(
                eventKey,
                "eventKey não deve ser nulo"
        );

        Objects.requireNonNull(
                eventType,
                "eventType não deve ser nulo"
        );

        Objects.requireNonNull(
                payload,
                "payload não deve ser nulo"
        );

        Objects.requireNonNull(
                occurredAt,
                "occurredAt não deve ser nulo"
        );

        if (topic.isBlank()) {
            throw new IllegalArgumentException(
                    "topic não deve ser vazio"
            );
        }

        if (eventKey.isBlank()) {
            throw new IllegalArgumentException(
                    "eventKey não deve ser vazio"
            );
        }

        if (eventType.isBlank()) {
            throw new IllegalArgumentException(
                    "eventType não deve ser vazio"
            );
        }

        if (schemaVersion < 1) {
            throw new IllegalArgumentException(
                    "schemaVersion deve ser maior que zero"
            );
        }

        if (payload.isBlank()) {
            throw new IllegalArgumentException(
                    "payload não deve ser vazio"
            );
        }
    }

    public static IntegrationEventMessage from(OutboxEvent event) {
        Objects.requireNonNull(
                event,
                "event não deve ser nulo"
        );

        return new IntegrationEventMessage(
                event.id(),
                event.topic(),
                event.eventKey(),
                event.eventType(),
                event.schemaVersion(),
                event.payload(),
                event.occurredAt()
        );
    }
}
