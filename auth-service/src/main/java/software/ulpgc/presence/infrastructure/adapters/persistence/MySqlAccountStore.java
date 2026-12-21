package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.ports.AccountStore;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class MySqlAccountStore implements AccountStore {
    private static final String createTable = """
            CREATE TABLE IF NOT EXISTS accounts (
                account_id VARCHAR(64) PRIMARY KEY,
                email VARCHAR(254) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                employee_id VARCHAR(64) NULL,
                role VARCHAR(16) NOT NULL,
                active BOOLEAN NOT NULL)""";
    private static final String selectById = "SELECT * FROM accounts WHERE account_id = ?";
    private static final String selectByEmail = "SELECT * FROM accounts WHERE email = ?";
    private static final String selectManager = "SELECT * FROM accounts WHERE role = ? LIMIT 1";
    private static final String insert = """
            INSERT IGNORE INTO accounts (account_id, email, password_hash, employee_id, role, active)
            VALUES (?, ?, ?, ?, ?, ?)""";
    private static final String closeAccount = "UPDATE accounts SET active = FALSE WHERE account_id = ?";
    private static final String changePassword = "UPDATE accounts SET password_hash = ? WHERE account_id = ?";
    private final MySqlDatabase database;


    public MySqlAccountStore(MySqlDatabase database) {
        this.database = database;
    }

    public MySqlAccountStore createTableIfMissing() {
        database.update(createTable);
        return this;
    }

    @Override
    public Optional<Account> find(String id) {
        return database.findOne(this::accountIn, selectById, id);
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return database.findOne(this::accountIn, selectByEmail, email);
    }

    @Override
    public boolean add(Account account) {
        return database.update(insert, account.id(), account.email(), account.passwordHash(),
                account.employeeId().orElse(null), account.role().name(), account.active()) > 0;
    }

    @Override
    public boolean hasManager() {
        return database.findOne(this::accountIn, selectManager, Role.MANAGER.name()).isPresent();
    }

    @Override
    public void close(String id) {
        database.update(closeAccount, id);
    }

    @Override
    public void changePassword(String id, String passwordHash) {
        database.update(changePassword, passwordHash, id);
    }

    private Account accountIn(ResultSet row) throws SQLException {
        return new Account(row.getString("account_id"), row.getString("email"), row.getString("password_hash"),
                Optional.ofNullable(row.getString("employee_id")), Role.valueOf(row.getString("role")), row.getBoolean("active"));
    }
}
