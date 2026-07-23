package smartfish.relay_service.outbox.application.port.out.observability;

import java.time.Duration;

public interface OutboxRelayTelemetry {

    void batchClaimed(int size);

    void publicationSucceeded(
            RelayEventTelemetryContext event,
            Duration duration
    );

    void publicationFailed(
            RelayEventTelemetryContext event,
            Duration duration
    );

    void eventMovedToDead(
            RelayEventTelemetryContext event
    );
}
