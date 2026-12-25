package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.ports.AssignmentStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MySqlAssignmentStore implements AssignmentStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS assignments (
                assignment_id VARCHAR(64) PRIMARY KEY,
                schedule_id VARCHAR(64) NOT NULL,
                employee_id VARCHAR(64),
                team_id VARCHAR(64),
                from_date DATE NOT NULL,
                to_date DATE,
                INDEX (employee_id),
                INDEX (team_id))""";
    private static final String insert = """
            INSERT INTO assignments (assignment_id, schedule_id, employee_id, team_id, from_date, to_date)
            VALUES (?, ?, ?, ?, ?, ?)""";
    private static final String end = "UPDATE assignments SET to_date = ? WHERE assignment_id = ?";
    private static final String selectById = "SELECT * FROM assignments WHERE assignment_id = ?";
    private static final String selectAll = "SELECT * FROM assignments ORDER BY from_date";
    private static final String selectOf = "SELECT * FROM assignments WHERE employee_id <=> ? AND team_id <=> ? ORDER BY from_date";
    private final MySqlDatabase database;

    public MySqlAssignmentStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlAssignmentStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public void add(SavedAssignment saved) {
        Assignment assignment = saved.assignment();
        database.update(insert, saved.id(), assignment.scheduleId(), assignment.employeeId().orElse(null),
                assignment.teamId().orElse(null), assignment.from(), assignment.to().orElse(null));
    }

    @Override
    public void end(String id, LocalDate to) {
        database.update(end, to, id);
    }

    @Override
    public Optional<SavedAssignment> find(String id) {
        return database.findOne(this::assignmentIn, selectById, id);
    }

    @Override
    public List<SavedAssignment> findAll() {
        return database.findAll(this::assignmentIn, selectAll);
    }

    @Override
    public List<SavedAssignment> findOf(Optional<String> employeeId, Optional<String> teamId) {
        return database.findAll(this::assignmentIn, selectOf, employeeId.orElse(null), teamId.orElse(null));
    }

    private SavedAssignment assignmentIn(ResultSet row) throws SQLException {
        return new SavedAssignment(row.getString("assignment_id"), new Assignment(row.getString("schedule_id"),
                Optional.ofNullable(row.getString("employee_id")), Optional.ofNullable(row.getString("team_id")),
                row.getObject("from_date", LocalDate.class), Optional.ofNullable(row.getObject("to_date", LocalDate.class))));
    }
}
