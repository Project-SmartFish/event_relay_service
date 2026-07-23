package smartfish.relay_service.outbox.application.port.out.persistence;

import smartfish.relay_service.outbox.domain.model.OutboxEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository {

    List<OutboxEvent> claimReadyEvents(
            int batchSize,
            String workerId,
            Instant expiredClaimBefore
    );

    void markPublished(
            UUID eventId,
            String workerId,
            Instant publishedAt
    );

    boolean markForRetry(
            UUID eventId,
            String workerId,
            int attempts,
            Instant nextAttemptAt,
            String failureReason
    );

    boolean markDead(
            UUID eventId,
            String workerId,
            int attempts,
            String failedReason
    );
}
