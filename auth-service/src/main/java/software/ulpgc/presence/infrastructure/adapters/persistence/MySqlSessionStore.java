package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.architecture.ports.SessionStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

public class MySqlSessionStore implements SessionStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS sessions (
                token VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
                account_id VARCHAR(64) NOT NULL,
                expires_at DATETIME NOT NULL)""";
    private static final String select = "SELECT * FROM sessions WHERE token = ?";
    private static final String insert = "INSERT INTO sessions (token, account_id, expires_at) VALUES (?, ?, ?)";
    private static final String delete = "DELETE FROM sessions WHERE token = ?";
    private static final String deleteExpired = "DELETE FROM sessions WHERE expires_at <= ?";
    private final MySqlDatabase database;

    public MySqlSessionStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlSessionStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public Optional<Session> find(String token) {
        return database.findOne(this::sessionIn, select, token);
    }

    @Override
    public void add(Session session) {
        database.update(insert, session.token(), session.accountId(), utcTimeOf(session.expiresAt()));
    }

    @Override
    public void remove(String token) {
        database.update(delete, token);
    }

    @Override
    public void removeExpiredAt(Instant now) {
        database.update(deleteExpired, utcTimeOf(now));
    }

    private Session sessionIn(ResultSet row) throws SQLException {
        return new Session(row.getString("token"), row.getString("account_id"),
                row.getObject("expires_at", LocalDateTime.class).toInstant(ZoneOffset.UTC));
    }

    private LocalDateTime utcTimeOf(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
