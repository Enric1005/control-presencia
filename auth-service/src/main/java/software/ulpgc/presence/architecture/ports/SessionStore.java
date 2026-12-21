package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Session;

import java.time.Instant;
import java.util.Optional;

public interface SessionStore {
    Optional<Session> find(String token);

    void add(Session session);

    void remove(String token);

    void removeExpiredAt(Instant now);
}
