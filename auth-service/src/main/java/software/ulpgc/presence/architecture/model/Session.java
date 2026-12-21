package software.ulpgc.presence.architecture.model;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record Session(String token, String accountId, Instant expiresAt) {
    private static final Duration duration = Duration.ofDays(7);

    public static Session startingAt(Instant now, String token, String accountId) {
        return new Session(token, accountId, now.plus(duration).truncatedTo(ChronoUnit.SECONDS));
    }

    public boolean isValidAt(Instant now) {
        return now.isBefore(expiresAt);
    }
}
