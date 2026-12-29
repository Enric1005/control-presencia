package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentFilter;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.ports.IncidentStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlIncidentStore implements IncidentStore {
    private static final String createIncidents = """
            CREATE TABLE IF NOT EXISTS incidents (
                incident_id VARCHAR(64) PRIMARY KEY,
                employee_id VARCHAR(64) NOT NULL,
                workday_date DATE NOT NULL,
                slot_start DATETIME NOT NULL,
                type VARCHAR(16) NOT NULL,
                status VARCHAR(32) NOT NULL,
                version INT NOT NULL,
                UNIQUE (employee_id, workday_date, slot_start, type))""";
    private static final String createChanges = """
            CREATE TABLE IF NOT EXISTS incident_changes (
                incident_id VARCHAR(64) NOT NULL,
                number INT NOT NULL,
                status VARCHAR(32) NOT NULL,
                author_id VARCHAR(64),
                text VARCHAR(500),
                at DATETIME(6) NOT NULL,
                PRIMARY KEY (incident_id, number))""";
    private static final String insertIncident = """
            INSERT IGNORE INTO incidents (incident_id, employee_id, workday_date, slot_start, type, status, version)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";
    private static final String updateIncident = "UPDATE incidents SET status = ?, version = ? WHERE incident_id = ? AND version = ?";
    private static final String insertChange = "INSERT INTO incident_changes (incident_id, number, status, author_id, text, at) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String select = """
            SELECT i.incident_id, i.employee_id, i.workday_date, i.slot_start, i.type, c.status, c.author_id, c.text, c.at
            FROM incidents i JOIN incident_changes c USING (incident_id)
            """;
    private static final String order = " ORDER BY i.workday_date, i.slot_start, i.type, i.incident_id, c.number";
    private static final String selectById = select + "WHERE i.incident_id = ?" + order;
    private static final String selectOn = select + "WHERE i.employee_id = ? AND i.workday_date = ?" + order;
    private static final String selectFiltered = select + """
            WHERE i.employee_id = COALESCE(?, i.employee_id)
                AND i.status = COALESCE(?, i.status)
                AND i.type = COALESCE(?, i.type)
                AND i.workday_date BETWEEN COALESCE(?, i.workday_date) AND COALESCE(?, i.workday_date)""" + order;
    private final MySqlDatabase database;

    public MySqlIncidentStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlIncidentStore createTablesIfMissing() {
        database.update(createIncidents);
        database.update(createChanges);
        return this;
    }

    @Override
    public boolean add(Incident incident) {
        return database.updateAll(
                new SqlChange(insertIncident, incident.id(), incident.employeeId(), incident.workdayDate(),
                        utcTimeOf(incident.slotStart()), incident.type().name(), incident.status().name(), versionOf(incident)),
                lastChangeOf(incident));
    }

    @Override
    public boolean update(Incident incident) {
        return database.updateAll(
                new SqlChange(updateIncident, incident.status().name(), versionOf(incident), incident.id(), versionOf(incident) - 1),
                lastChangeOf(incident));
    }

    @Override
    public Optional<Incident> find(String id) {
        return incidentsIn(database.findAll(this::rowIn, selectById, id)).stream().findFirst();
    }

    @Override
    public List<Incident> findOn(String employeeId, LocalDate workdayDate) {
        return incidentsIn(database.findAll(this::rowIn, selectOn, employeeId, workdayDate));
    }

    @Override
    public List<Incident> findAll(IncidentFilter filter) {
        return incidentsIn(database.findAll(this::rowIn, selectFiltered,
                filter.employeeId().orElse(null), filter.status().map(Enum::name).orElse(null),
                filter.type().map(Enum::name).orElse(null), filter.from().orElse(null), filter.to().orElse(null)));
    }

    private int versionOf(Incident incident) {
        return incident.changes().size();
    }

    private SqlChange lastChangeOf(Incident incident) {
        IncidentChange change = incident.changes().getLast();
        return new SqlChange(insertChange, incident.id(), versionOf(incident), change.status().name(),
                change.authorId().orElse(null), change.text().orElse(null), utcTimeOf(change.at()));
    }

    private List<Incident> incidentsIn(List<Incident> rows) {
        List<Incident> incidents = new ArrayList<>();
        for (Incident row : rows) {
            if (continuesLast(incidents, row)) incidents.add(incidents.removeLast().with(row.changes().getFirst()));
            else incidents.add(row);
        }
        return List.copyOf(incidents);
    }

    private boolean continuesLast(List<Incident> incidents, Incident row) {
        return !incidents.isEmpty() && incidents.getLast().id().equals(row.id());
    }

    private Incident rowIn(ResultSet row) throws SQLException {
        return new Incident(row.getString("incident_id"), row.getString("employee_id"),
                row.getObject("workday_date", LocalDate.class), instantIn(row, "slot_start"),
                IncidentType.valueOf(row.getString("type")), List.of(changeIn(row)));
    }

    private IncidentChange changeIn(ResultSet row) throws SQLException {
        return new IncidentChange(IncidentStatus.valueOf(row.getString("status")), Optional.ofNullable(row.getString("author_id")),
                Optional.ofNullable(row.getString("text")), instantIn(row, "at"));
    }

    private Instant instantIn(ResultSet row, String column) throws SQLException {
        return row.getObject(column, LocalDateTime.class).toInstant(ZoneOffset.UTC);
    }

    private LocalDateTime utcTimeOf(Instant instant) {
        return LocalDateTime.ofInstant(instant.truncatedTo(ChronoUnit.MICROS), ZoneOffset.UTC);
    }
}
