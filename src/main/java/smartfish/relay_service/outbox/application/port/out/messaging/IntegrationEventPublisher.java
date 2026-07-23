package smartfish.relay_service.outbox.application.port.out.messaging;

import smartfish.relay_service.outbox.domain.model.OutboxEvent;

import java.time.Duration;

public interface IntegrationEventPublisher {

    void publish(IntegrationEventMessage message, Duration timeout);
}
