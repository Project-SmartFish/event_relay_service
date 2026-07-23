package smartfish.relay_service.outbox.domain.model;

public enum OutboxStatus {
    PENDING,
    PROCESSING,
    RETRY,
    PUBLISHED,
    DEAD
}
