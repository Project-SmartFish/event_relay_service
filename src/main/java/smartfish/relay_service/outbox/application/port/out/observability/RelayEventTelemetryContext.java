package smartfish.relay_service.outbox.application.port.out.observability;

import smartfish.relay_service.outbox.domain.model.OutboxEvent;

import java.util.Objects;
import java.util.UUID;

public record RelayEventTelemetryContext(
        UUID eventId,
        String topic,
        String eventType,
        int attempts
) {
    public RelayEventTelemetryContext {
        Objects.requireNonNull(
                eventId,
                "eventId não deve ser nulo"
        );

        Objects.requireNonNull(
                topic,
                "topic não deve ser nulo"
        );

        Objects.requireNonNull(
                eventType,
                "eventType não deve ser nulo"
        );

        if (topic.isBlank()) {
            throw new IllegalArgumentException(
                    "topic não deve ser vazio"
            );
        }

        if (eventType.isBlank()) {
            throw new IllegalArgumentException(
                    "eventType não deve ser vazio"
            );
        }

        if (attempts < 0) {
            throw new IllegalArgumentException(
                    "attempts não deve ser negativo"
            );
        }
    }

    public static RelayEventTelemetryContext from(OutboxEvent event) {
        Objects.requireNonNull(
                event,
                "event não deve ser nulo"
        );

        return new RelayEventTelemetryContext(
                event.id(),
                event.topic(),
                event.eventType(),
                event.attempts()
        );
    }
}
