package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.ports.HolidayStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MySqlHolidayStore implements HolidayStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS holidays (
                center_id VARCHAR(64) NOT NULL,
                date DATE NOT NULL,
                name VARCHAR(100) NOT NULL,
                PRIMARY KEY (center_id, date))""";
    private static final String insert = "INSERT IGNORE INTO holidays (center_id, date, name) VALUES (?, ?, ?)";
    private static final String selectByYear = "SELECT * FROM holidays WHERE center_id = ? AND YEAR(date) = ? ORDER BY date";
    private static final String delete = "DELETE FROM holidays WHERE center_id = ? AND date = ?";
    private final MySqlDatabase database;

    public MySqlHolidayStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlHolidayStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public boolean add(String centerId, Holiday holiday) {
        return database.update(insert, centerId, holiday.date(), holiday.name()) > 0;
    }

    @Override
    public List<Holiday> findByYear(String centerId, int year) {
        return database.findAll(this::holidayIn, selectByYear, centerId, year);
    }

    @Override
    public void remove(String centerId, LocalDate date) {
        database.update(delete, centerId, date);
    }

    private Holiday holidayIn(ResultSet row) throws SQLException {
        return new Holiday(row.getObject("date", LocalDate.class), row.getString("name"));
    }
}
