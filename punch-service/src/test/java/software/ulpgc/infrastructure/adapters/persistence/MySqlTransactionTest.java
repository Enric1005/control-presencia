package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.SqlChange;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlTransactionTest {
    private static final String insert = "INSERT INTO transaction_notes (text) VALUES (?)";
    private static final String takeSeat = "INSERT IGNORE INTO transaction_seats (seat) VALUES (?)";
    private final MySqlDatabase database = TestDatabase.connect();

    @BeforeEach
    void createTables() {
        dropTables();
        database.update("CREATE TABLE transaction_notes (text VARCHAR(64) NOT NULL)");
        database.update("CREATE TABLE transaction_seats (seat VARCHAR(64) PRIMARY KEY)");
    }

    @AfterEach
    void dropTables() {
        database.update("DROP TABLE IF EXISTS transaction_notes");
        database.update("DROP TABLE IF EXISTS transaction_seats");
    }

    @Test
    void savesAllTheChanges() {
        assertThat(database.updateAll(new SqlChange(insert, "first"), new SqlChange(insert, "second"))).isTrue();
        assertThat(notes()).isEqualTo(2);
    }

    @Test
    void savesNothingWhenOneChangesNoRows() {
        assertThat(database.updateAll(new SqlChange(insert, "first"),
                new SqlChange("DELETE FROM transaction_notes WHERE text = ?", "unknown"))).isFalse();
        assertThat(notes()).isZero();
    }

    @Test
    void savesNothingWhenOneFails() {
        assertThatThrownBy(() -> database.updateAll(new SqlChange(insert, "first"),
                new SqlChange("INSERT INTO nowhere (text) VALUES (?)", "second")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(notes()).isZero();
    }

    @Test
    void onlyOneOfTwoSimultaneousRequestsSaves() throws Exception {
        Callable<Boolean> request = () -> database.updateAll(new SqlChange(takeSeat, "ana"), new SqlChange(insert, "ana"));
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            List<Future<Boolean>> results = executor.invokeAll(List.of(request, request));
            assertThat(List.of(results.get(0).get(), results.get(1).get())).containsExactlyInAnyOrder(true, false);
        }
        assertThat(notes()).isEqualTo(1);
    }

    private int notes() {
        return database.findOne(row -> row.getInt(1), "SELECT COUNT(*) FROM transaction_notes").orElseThrow();
    }
}
