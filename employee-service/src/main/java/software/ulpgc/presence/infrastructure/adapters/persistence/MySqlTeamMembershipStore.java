package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.ports.TeamMembershipStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MySqlTeamMembershipStore implements TeamMembershipStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS team_memberships (
                membership_id VARCHAR(64) PRIMARY KEY,
                employee_id VARCHAR(64) NOT NULL,
                team_id VARCHAR(64) NOT NULL,
                from_date DATE NOT NULL,
                to_date DATE,
                INDEX (employee_id, from_date))""";
    private static final String save = """
            INSERT INTO team_memberships (membership_id, employee_id, team_id, from_date, to_date) VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE to_date = VALUES(to_date)""";
    private static final String selectLast = "SELECT * FROM team_memberships WHERE employee_id = ? ORDER BY from_date DESC LIMIT 1";
    private static final String selectBetween = """
            SELECT * FROM team_memberships WHERE from_date <= ? AND (to_date IS NULL OR to_date >= ?)
            ORDER BY employee_id, from_date""";
    private static final String deleteLater = "DELETE FROM team_memberships WHERE employee_id = ? AND from_date > ?";
    private static final String endCurrent = """
            UPDATE team_memberships SET to_date = ? WHERE employee_id = ? AND (to_date IS NULL OR to_date > ?)""";
    private final MySqlDatabase database;

    public MySqlTeamMembershipStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlTeamMembershipStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public Optional<TeamMembership> findLast(String employeeId) {
        return database.findOne(this::membershipIn, selectLast, employeeId);
    }

    @Override
    public List<TeamMembership> findBetween(LocalDate from, LocalDate to) {
        return database.findAll(this::membershipIn, selectBetween, to, from);
    }

    @Override
    public void save(TeamMembership membership) {
        database.update(save, membership.id(), membership.employeeId(), membership.teamId(), membership.from(), membership.to().orElse(null));
    }

    @Override
    public void endAllOf(String employeeId, LocalDate lastDay) {
        database.update(deleteLater, employeeId, lastDay);
        database.update(endCurrent, lastDay, employeeId, lastDay);
    }

    private TeamMembership membershipIn(ResultSet row) throws SQLException {
        return new TeamMembership(row.getString("membership_id"), row.getString("employee_id"), row.getString("team_id"),
                row.getObject("from_date", LocalDate.class), Optional.ofNullable(row.getObject("to_date", LocalDate.class)));
    }
}
