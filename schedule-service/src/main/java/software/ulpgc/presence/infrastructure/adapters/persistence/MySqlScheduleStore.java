package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MySqlScheduleStore implements ScheduleStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS schedules (
                schedule_id VARCHAR(64) PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                data JSON NOT NULL)""";
    private static final String insert = "INSERT INTO schedules (schedule_id, name, data) VALUES (?, ?, ?)";
    private static final String selectById = "SELECT * FROM schedules WHERE schedule_id = ?";
    private static final String selectAll = "SELECT * FROM schedules ORDER BY name";
    private final MySqlDatabase database;

    public MySqlScheduleStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlScheduleStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public void add(SavedSchedule schedule) {
        database.update(insert, schedule.id(), schedule.name(), schedule.data());
    }

    @Override
    public Optional<SavedSchedule> find(String id) {
        return database.findOne(this::scheduleIn, selectById, id);
    }

    @Override
    public List<SavedSchedule> findAll() {
        return database.findAll(this::scheduleIn, selectAll);
    }

    private SavedSchedule scheduleIn(ResultSet row) throws SQLException {
        return new SavedSchedule(row.getString("schedule_id"), row.getString("name"), row.getString("data"));
    }
}
