package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.ports.PunchStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class MySqlPunchStore implements PunchStore {
    private static final String createPunches = """
            CREATE TABLE IF NOT EXISTS punches (
                punch_id VARCHAR(64) PRIMARY KEY,
                employee_id VARCHAR(64) NOT NULL,
                workday_date DATE NOT NULL,
                slot_start DATETIME NOT NULL,
                type VARCHAR(16) NOT NULL,
                at DATETIME(6) NOT NULL,
                recorded_at DATETIME(6) NOT NULL,
                origin VARCHAR(16) NOT NULL,
                author_id VARCHAR(64),
                reason VARCHAR(500),
                replaces_id VARCHAR(64) UNIQUE,
                INDEX (employee_id, workday_date))""";
    private static final String createOpenEntries = """
            CREATE TABLE IF NOT EXISTS open_entries (
                employee_id VARCHAR(64) PRIMARY KEY,
                punch_id VARCHAR(64) NOT NULL,
                exit_at DATETIME NOT NULL,
                close_at DATETIME NOT NULL,
                INDEX (close_at))""";
    private static final String punchValues = """
            INTO punches (punch_id, employee_id, workday_date, slot_start, type, at, recorded_at, origin,
                author_id, reason, replaces_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String insertPunch = "INSERT " + punchValues;
    private static final String insertCorrection = "INSERT IGNORE " + punchValues;
    private static final String openEntry = "INSERT IGNORE INTO open_entries (employee_id, punch_id, exit_at, close_at) VALUES (?, ?, ?, ?)";
    private static final String closeEntry = "DELETE FROM open_entries WHERE employee_id = ?";
    private static final String selectById = "SELECT * FROM punches WHERE punch_id = ?";
    private static final String selectBetween = "SELECT * FROM punches WHERE employee_id = ? AND workday_date BETWEEN ? AND ? ORDER BY at, recorded_at";
    private static final String selectOpen = "SELECT p.*, o.exit_at, o.close_at FROM open_entries o JOIN punches p USING (punch_id) ";
    private static final String selectOpenOf = selectOpen + "WHERE o.employee_id = ?";
    private static final String selectToClose = selectOpen + "WHERE o.close_at <= ? ORDER BY o.close_at";
    private final MySqlDatabase database;

    public MySqlPunchStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlPunchStore createTablesIfMissing() {
        database.update(createPunches);
        database.update(createOpenEntries);
        return this;
    }

    @Override
    public Optional<Punch> find(String id) {
        return database.findOne(this::punchIn, selectById, id);
    }

    @Override
    public List<Punch> findBetween(String employeeId, LocalDate from, LocalDate to) {
        return database.findAll(this::punchIn, selectBetween, employeeId, from, to);
    }

    @Override
    public Optional<OpenEntry> findOpenEntry(String employeeId) {
        return database.findOne(this::openEntryIn, selectOpenOf, employeeId);
    }

    @Override
    public List<OpenEntry> findEntriesToClose(Instant now) {
        return database.findAll(this::openEntryIn, selectToClose, utcTimeOf(now));
    }

    @Override
    public boolean recordEntry(OpenEntry entry) {
        Punch punch = entry.punch();
        return database.updateAll(
                new SqlChange(openEntry, punch.employeeId(), punch.id(), utcTimeOf(entry.exitAt()), utcTimeOf(entry.closeAt())),
                new SqlChange(insertPunch, valuesOf(punch)));
    }

    @Override
    public boolean recordExit(Punch exit) {
        return database.updateAll(
                new SqlChange(closeEntry, exit.employeeId()),
                new SqlChange(insertPunch, valuesOf(exit)));
    }

    @Override
    public boolean recordCorrection(Punch correction) {
        return database.update(insertCorrection, valuesOf(correction)) == 1;
    }

    private Object[] valuesOf(Punch punch) {
        return new Object[]{punch.id(), punch.employeeId(), punch.workdayDate(), utcTimeOf(punch.slotStart()),
                punch.type().name(), utcTimeOf(punch.at()), utcTimeOf(punch.recordedAt()), punch.origin().name(),
                punch.authorId().orElse(null), punch.reason().orElse(null), punch.replacesId().orElse(null)};
    }

    private OpenEntry openEntryIn(ResultSet row) throws SQLException {
        return new OpenEntry(punchIn(row), instantIn(row, "exit_at"), instantIn(row, "close_at"));
    }

    private Punch punchIn(ResultSet row) throws SQLException {
        return new Punch(row.getString("punch_id"), row.getString("employee_id"),
                row.getObject("workday_date", LocalDate.class), instantIn(row, "slot_start"),
                PunchType.valueOf(row.getString("type")), instantIn(row, "at"), instantIn(row, "recorded_at"),
                PunchOrigin.valueOf(row.getString("origin")), Optional.ofNullable(row.getString("author_id")),
                Optional.ofNullable(row.getString("reason")), Optional.ofNullable(row.getString("replaces_id")));
    }

    private Instant instantIn(ResultSet row, String column) throws SQLException {
        return row.getObject(column, LocalDateTime.class).toInstant(ZoneOffset.UTC);
    }

    private LocalDateTime utcTimeOf(Instant instant) {
        return LocalDateTime.ofInstant(instant.truncatedTo(ChronoUnit.MICROS), ZoneOffset.UTC);
    }
}
