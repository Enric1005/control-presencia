package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.ports.TeamStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MySqlTeamStore implements TeamStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS teams (
                team_id VARCHAR(64) PRIMARY KEY,
                name VARCHAR(100) NOT NULL)""";
    private static final String insert = "INSERT INTO teams (team_id, name) VALUES (?, ?)";
    private static final String selectAll = "SELECT * FROM teams ORDER BY name";
    private static final String selectById = "SELECT * FROM teams WHERE team_id = ?";
    private final MySqlDatabase database;

    public MySqlTeamStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlTeamStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public void add(Team team) {
        database.update(insert, team.id(), team.name());
    }

    @Override
    public List<Team> findAll() {
        return database.findAll(this::teamIn, selectAll);
    }

    @Override
    public Optional<Team> find(String id) {
        return database.findOne(this::teamIn, selectById, id);
    }

    private Team teamIn(ResultSet row) throws SQLException {
        return new Team(row.getString("team_id"), row.getString("name"));
    }
}
