package smartfish.relay_service.outbox.domain.policy;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record RetryPolicy(
        int maxAttempts,
        Duration initialBackoff,
        Duration maxBackoff

) {
    public RetryPolicy {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException(
                    "maxAttempts deve ser maior que 0"
            );
        }

        Objects.requireNonNull(
                initialBackoff,
                "initialBackoff não deve ser nulo"
        );

        Objects.requireNonNull(
                maxBackoff,
                "macBackoff não deve ser nulo"
        );

        if (initialBackoff.isZero()
                || initialBackoff().isNegative()) {
            throw new IllegalArgumentException(
                    "initialBackoff deve ser positivo"
            );
        }

        if (maxBackoff.isZero()
                || maxBackoff().isNegative()) {
            throw new IllegalArgumentException(
                    "maxBackodd deve ser positivo"
            );
        }

        if (maxBackoff.compareTo(initialBackoff) < 0) {
            throw new IllegalArgumentException(
                    "maxBackoff não pode ser menor que initialBackoff"
            );
        }
    }

    public RetryDecision evaluateFailure(int currentAttempts, Instant now) {
        Objects.requireNonNull(
                now,
                "now não deve ser nulo"
        );

        if (currentAttempts < 0) {
            throw new IllegalArgumentException(
                    "currentAttempts não pode ser negativo"
            );
        }

        if (currentAttempts >= maxAttempts) {
            throw new IllegalArgumentException(
                    "O evento já atingiu o número máximo de tentativas"
            );
        }

        int nextAttempts = currentAttempts + 1;

        if (nextAttempts >= maxAttempts) {
            return new RetryDecision.Dead(nextAttempts);
        }

        Duration backoff = calculateBackoff(nextAttempts);

        return new RetryDecision.Retry(
                nextAttempts,
                now.plus(backoff)
        );
    }

    public Duration calculateBackoff(int failedAttempts) {
        Duration backoff = initialBackoff;

        for (int attempt = 1;
             attempt <= failedAttempts;
             attempt++) {

            try {
                backoff = backoff.multipliedBy(2);
            } catch (ArithmeticException e) {
                return backoff;
            }

            if (backoff.compareTo(maxBackoff) >= 0) {
                return maxBackoff;
            }

        }

        return backoff;
    }
}
