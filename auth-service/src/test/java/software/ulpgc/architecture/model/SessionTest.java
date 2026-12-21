package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Session;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SessionTest {

    @Test
    void lastsSevenDaysWithoutFractionsOfASecond() {
        Session session = Session.startingAt(Instant.parse("2026-12-08T10:00:00.123Z"), "token-1", "account-1");

        assertThat(session).isEqualTo(new Session("token-1", "account-1", Instant.parse("2026-12-15T10:00:00Z")));
    }

    @Test
    void isValidUntilItExpires() {
        Session session = new Session("token-1", "account-1", Instant.parse("2026-12-15T10:00:00Z"));

        assertThat(session.isValidAt(Instant.parse("2026-12-15T09:59:59Z"))).isTrue();
        assertThat(session.isValidAt(Instant.parse("2026-12-15T10:00:00Z"))).isFalse();
    }
}
