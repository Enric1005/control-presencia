package software.ulpgc.presence.infrastructure.adapters.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlDatabase {
    private final String url;
    private final String user;
    private final String password;

    public MySqlDatabase(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public int update(String sql, Object... values) {
        return run(connection -> statement(connection, sql, values).executeUpdate());
    }

    public boolean updateAll(SqlChange... changes){
        return run(connection -> commitAll(connection, changes));
    }

    private boolean commitAll(Connection connection, SqlChange... changes) throws SQLException {
        connection.setAutoCommit(false);
        boolean applied = applyAll(connection, changes);
        if (applied) connection.commit();
        else connection.rollback();
        return applied;
    }

    private boolean applyAll(Connection connection, SqlChange... changes) throws SQLException {
        for (SqlChange change : changes) {
            if (statement(connection, change.sql(), change.values()).executeUpdate() == 0) return false;
        }
        return true;
    }

    public <T> Optional<T> findOne(RowReader<T> reader, String sql, Object... values) {
        return run(connection -> firstOf(statement(connection, sql, values).executeQuery(), reader));
    }

    public <T> List<T> findAll(RowReader<T> reader, String sql, Object... values) {
        return run(connection -> allOf(statement(connection, sql, values).executeQuery(), reader));
    }

    private <T> T run(SqlAction<T> action) {
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            return action.run(connection);
        } catch (SQLException exception) {
            throw new IllegalStateException("MySQL error: " + exception.getMessage(), exception);
        }
    }

    private PreparedStatement statement(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int index = 0; index < values.length; index++) {
            statement.setObject(index + 1, values[index]);
        }
        return statement;
    }

    private <T> Optional<T> firstOf(ResultSet rows, RowReader<T> reader) throws SQLException {
        if (!rows.next()) return Optional.empty();
        return Optional.of(reader.read(rows));
    }

    private <T> List<T> allOf(ResultSet rows, RowReader<T> reader) throws SQLException {
        List<T> all = new ArrayList<>();
        while (rows.next()) {
            all.add(reader.read(rows));
        }
        return List.copyOf(all);
    }

    public interface RowReader<T> {
        T read(ResultSet row) throws SQLException;
    }

    private interface SqlAction<T> {
        T run(Connection connection) throws SQLException;
    }
}
