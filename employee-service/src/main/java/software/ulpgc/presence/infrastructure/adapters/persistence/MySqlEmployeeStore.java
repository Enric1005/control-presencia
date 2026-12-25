package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.ports.EmployeeStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MySqlEmployeeStore implements EmployeeStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS employees (
                employee_id VARCHAR(64) PRIMARY KEY,
                code VARCHAR(20) NOT NULL UNIQUE,
                name VARCHAR(100) NOT NULL,
                center_id VARCHAR(64) NOT NULL,
                active BOOLEAN NOT NULL)""";
    private static final String insert = "INSERT IGNORE INTO employees (employee_id, code, name, center_id, active) VALUES (?, ?, ?, ?, ?)";
    private static final String selectById = "SELECT * FROM employees WHERE employee_id = ?";
    private static final String selectAll = "SELECT * FROM employees ORDER BY name";
    private final MySqlDatabase database;

    public MySqlEmployeeStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlEmployeeStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public boolean add(Employee employee) {
        return database.update(insert, employee.id(), employee.code(), employee.name(), employee.centerId(), employee.active()) > 0;
    }

    @Override
    public Optional<Employee> find(String id) {
        return database.findOne(this::employeeIn, selectById, id);
    }

    @Override
    public List<Employee> findAll() {
        return database.findAll(this::employeeIn, selectAll);
    }

    private Employee employeeIn(ResultSet row) throws SQLException {
        return new Employee(row.getString("employee_id"), row.getString("code"), row.getString("name"),
                row.getString("center_id"), row.getBoolean("active"));
    }
}
