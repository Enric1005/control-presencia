package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.ports.CenterStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

public class MySqlCenterStore implements CenterStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS centers (
                center_id VARCHAR(64) PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                time_zone VARCHAR(64) NOT NULL,
                closing_time TIME NULL)""";
    private static final String insert = "INSERT INTO centers (center_id, name, time_zone, closing_time) VALUES (?, ?, ?, ?)";
    private static final String selectById = "SELECT * FROM centers WHERE center_id = ?";
    private static final String selectAll = "SELECT * FROM centers ORDER BY name";
    private final MySqlDatabase database;

    public MySqlCenterStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlCenterStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public void add(Center center) {
        database.update(insert, center.id(), center.name(), center.timeZone().getId(), center.closingTime().orElse(null));
    }

    @Override
    public Optional<Center> find(String id) {
        return database.findOne(this::centerIn, selectById, id);
    }

    @Override
    public List<Center> findAll() {
        return database.findAll(this::centerIn, selectAll);
    }

    private Center centerIn(ResultSet row) throws SQLException {
        return new Center(
                row.getString("center_id"),
                row.getString("name"),
                ZoneId.of(row.getString("time_zone")),
                Optional.ofNullable(row.getObject("closing_time", LocalTime.class)));
    }
}
