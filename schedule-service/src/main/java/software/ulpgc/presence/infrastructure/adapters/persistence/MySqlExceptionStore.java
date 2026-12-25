package software.ulpgc.presence.infrastructure.adapters.persistence;

import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.infrastructure.adapters.JsonTimeSlots;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MySqlExceptionStore implements ExceptionStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS exceptions (
                exception_id VARCHAR(64) PRIMARY KEY,
                employee_id VARCHAR(64) NOT NULL,
                from_date DATE NOT NULL,
                to_date DATE NOT NULL,
                reason VARCHAR(200) NOT NULL,
                data JSON NOT NULL,
                INDEX (employee_id))""";
    private static final String insert = "INSERT INTO exceptions (exception_id, employee_id, from_date, to_date, reason, data) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String delete = "DELETE FROM exceptions WHERE exception_id = ?";
    private static final String selectById = "SELECT * FROM exceptions WHERE exception_id = ?";
    private static final String selectAll = "SELECT * FROM exceptions ORDER BY from_date";
    private static final String selectOf = "SELECT * FROM exceptions WHERE employee_id = ? ORDER BY from_date";
    private final MySqlDatabase database;

    public MySqlExceptionStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlExceptionStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public void add(SavedException saved) {
        ScheduleException exception = saved.exception();
        database.update(insert, saved.id(), exception.employeeId(), exception.from(), exception.to(), exception.reason(),
                JsonTimeSlots.jsonOf(exception.slots()).toString());
    }

    @Override
    public void remove(String id) {
        database.update(delete, id);
    }

    @Override
    public Optional<SavedException> find(String id) {
        return database.findOne(this::exceptionIn, selectById, id);
    }

    @Override
    public List<SavedException> findAll() {
        return database.findAll(this::exceptionIn, selectAll);
    }

    @Override
    public List<SavedException> findOf(String employeeId) {
        return database.findAll(this::exceptionIn, selectOf, employeeId);
    }

    private SavedException exceptionIn(ResultSet row) throws SQLException {
        return new SavedException(row.getString("exception_id"), new ScheduleException(row.getString("employee_id"),
                row.getObject("from_date", LocalDate.class), row.getObject("to_date", LocalDate.class), row.getString("reason"),
                JsonTimeSlots.slotsIn(JsonParser.parseString(row.getString("data")).getAsJsonArray())));
    }
}
