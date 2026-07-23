package smartfish.relay_service.outbox.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record OutboxEvent (
        UUID id,
        String topic,
        String eventKey,
        String eventType,
        int schemaVersion,
        String payload,
        Instant occurredAt,
        OutboxStatus status,
        Instant nextAttemptAt,
        int attempts,
        Instant claimedAt,
        String claimedBy
) {
    public OutboxEvent {
        Objects.requireNonNull(id, "id não deve ser nulo");
        Objects.requireNonNull(topic, "topic não deve ser nulo");
        Objects.requireNonNull(eventKey, "eventKey não deve ser nulo");
        Objects.requireNonNull(eventType, "eventType não deve ser nulo");
        Objects.requireNonNull(payload, "payload não deve ser nulo");
        Objects.requireNonNull(occurredAt, "occurredAt não pode ser nulo");
        Objects.requireNonNull(status, "status não pode ser nulo");

        if (topic.isBlank()) {
            throw new IllegalArgumentException("tópico não deve ser vazio");
        }
        if (eventKey.isBlank()) {
            throw new IllegalArgumentException("eventKey não deve ser vazio");
        }
        if (eventType.isBlank()) {
            throw new IllegalArgumentException("eventType não deve ser vazio");
        }
        if(payload.isBlank()) {
            throw new IllegalArgumentException("payload não deve ser vazio");
        }
        if (schemaVersion < 1) {
            throw new IllegalArgumentException("schemaVersion deve ser maior que 0");
        }
        if (attempts < 0) {
            throw new IllegalArgumentException("attempts não deve ser negativa");
        }
    }

    public boolean isReadyToProcess(Instant now, Duration claimTimeout) {
        if (status == OutboxStatus.PUBLISHED || status == OutboxStatus.DEAD) {
            return false;
        }

        boolean isTime = nextAttemptAt == null || !nextAttemptAt.isAfter(now);

        return isTime && (status == OutboxStatus.PENDING
                        || status == OutboxStatus.RETRY
                        || isClaimExpired(now, claimTimeout));
    }

    public boolean isClaimExpired(Instant now, Duration timeout) {
        if (claimedAt == null || status != OutboxStatus.PROCESSING) {
            return false;
        }

        return !claimedAt.plus(timeout).isAfter(now);
    }

    public OutboxEvent claim(String workerId, Instant now) {
        Objects.requireNonNull(workerId, "workerId não deve ser nulo");

        if (workerId.isBlank()) {
            throw new IllegalArgumentException("workerId não deve ser vazio");
        }

        return new OutboxEvent(
                id, topic, eventKey, eventType, schemaVersion, payload,
                occurredAt, OutboxStatus.PROCESSING, nextAttemptAt,
                attempts, now, workerId
        );
    }

    public OutboxEvent markAsPublished() {
        return new OutboxEvent(
                id, topic, eventKey, eventType, schemaVersion, payload,
                occurredAt, OutboxStatus.PUBLISHED, null,
                attempts, null, null
        );
    }

    public OutboxEvent markForRetry(
            int nextAttempts,
            Instant nextAttemptAt
    ) {
        if (status != OutboxStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Somente eventos em processamento podem ser enviados para retry"
            );
        }

        Objects.requireNonNull(nextAttemptAt, "nextAttemptAt não deve ser nulo");

        if (nextAttempts <= attempts) {
            throw new IllegalArgumentException(
                    "nextAttempts deve ser maior que attempts"
            );
        }

        return new OutboxEvent(
                id, topic, eventKey, eventType, schemaVersion,payload,
                occurredAt, OutboxStatus.RETRY, nextAttemptAt,
                nextAttempts, null, null
        );
    }

    public OutboxEvent markAsDead(
            int nextAttempts
    ) {
        if (status != OutboxStatus.PROCESSING) {
            throw new IllegalStateException(
                    "Somente eventos em processamento podem ser marcados como DEAD"
            );
        }

        if (nextAttempts <= attempts) {
            throw new IllegalArgumentException(
                    "nextAttempts deve ser maior que attempts"
            );
        }

        return new OutboxEvent(
                id, topic, eventKey, eventType, schemaVersion,payload,
                occurredAt, OutboxStatus.DEAD, null,
                nextAttempts, null, null
        );
    }
}
