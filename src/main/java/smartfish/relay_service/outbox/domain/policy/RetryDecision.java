package smartfish.relay_service.outbox.domain.policy;

import java.time.Instant;
import java.util.Objects;

public sealed interface RetryDecision
        permits RetryDecision.Retry, RetryDecision.Dead {

    int attempts();

    record Retry (
            int attempts,
            Instant nextAttemptAt
    ) implements RetryDecision {
        public Retry {

            if (attempts < 1) {
                throw new IllegalArgumentException(
                        "attempts deve ser maior que 0"
                );
            }

            Objects.requireNonNull(
                    nextAttemptAt,
                    "nextAttemptAt não deve ser nulo"
            );
        }
    }

    record Dead (
            int attempts
    ) implements RetryDecision {
        public Dead {
            if (attempts < 1) {
                throw new IllegalArgumentException(
                        "attempts deve ser maior que 0"
                );
            }
        }
    }
}
