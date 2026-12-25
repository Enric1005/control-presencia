package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlDatabaseTest {
    private final MySqlDatabase database = TestDatabase.connect();

    @Test
    void findsTheFirstRowWithTheGivenValues() {
        assertThat(database.findOne(row -> row.getInt(1), "SELECT ? + ?", 40, 2)).contains(42);
    }

    @Test
    void noRowsIsEmpty() {
        assertThat(database.findOne(row -> row.getInt(1), "SELECT 1 FROM DUAL WHERE 1 = 0")).isEmpty();
    }

    @Test
    void findsAllTheRowsInOrder() {
        assertThat(database.findAll(row -> row.getInt(1), "SELECT ? UNION ALL SELECT ?", 1, 2)).containsExactly(1, 2);
        assertThat(database.findAll(row -> row.getInt(1), "SELECT 1 FROM DUAL WHERE 1 = 0")).isEmpty();
    }

    @Test
    void turnsAnSqlErrorIntoAnIllegalStateException() {
        assertThatThrownBy(() -> database.update("DELETE FROM nowhere"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith("MySQL error");
    }
}
