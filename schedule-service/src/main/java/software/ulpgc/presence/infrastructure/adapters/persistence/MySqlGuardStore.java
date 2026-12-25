package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.ports.GuardStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

public class MySqlGuardStore implements GuardStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS guards (
                guard_id VARCHAR(64) PRIMARY KEY,
                employee_id VARCHAR(64) NOT NULL,
                starts_at DATETIME NOT NULL,
                ends_at DATETIME NOT NULL,
                INDEX (employee_id))""";
    private static final String insert = "INSERT INTO guards (guard_id, employee_id, starts_at, ends_at) VALUES (?, ?, ?, ?)";
    private static final String delete = "DELETE FROM guards WHERE guard_id = ?";
    private static final String selectById = "SELECT * FROM guards WHERE guard_id = ?";
    private static final String selectAll = "SELECT * FROM guards ORDER BY starts_at";
    private static final String selectOf = "SELECT * FROM guards WHERE employee_id = ? ORDER BY starts_at";
    private final MySqlDatabase database;

    public MySqlGuardStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlGuardStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public void add(SavedGuard saved) {
        Guard guard = saved.guard();
        database.update(insert, saved.id(), guard.employeeId(), utcTimeOf(guard.startsAt()), utcTimeOf(guard.endsAt()));
    }

    @Override
    public void remove(String id) {
        database.update(delete, id);
    }

    @Override
    public Optional<SavedGuard> find(String id) {
        return database.findOne(this::guardIn, selectById, id);
    }

    @Override
    public List<SavedGuard> findAll() {
        return database.findAll(this::guardIn, selectAll);
    }

    @Override
    public List<SavedGuard> findOf(String employeeId) {
        return database.findAll(this::guardIn, selectOf, employeeId);
    }

    private SavedGuard guardIn(ResultSet row) throws SQLException {
        return new SavedGuard(row.getString("guard_id"),
                new Guard(row.getString("employee_id"), instantIn(row, "starts_at"), instantIn(row, "ends_at")));
    }

    private Instant instantIn(ResultSet row, String column) throws SQLException {
        return row.getObject(column, LocalDateTime.class).toInstant(ZoneOffset.UTC);
    }

    private LocalDateTime utcTimeOf(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
