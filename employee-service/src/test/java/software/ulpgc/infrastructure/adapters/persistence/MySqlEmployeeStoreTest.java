package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlEmployeeStore;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlEmployeeStoreTest {
    private final MySqlDatabase database = TestDatabase.connect();
    private final Employee luis = new Employee(UUID.randomUUID().toString(), "000123", "Luis", "office", "account-1", true);
    private final Employee ana = new Employee(UUID.randomUUID().toString(), "000124", "Ana", "office", "account-1", false);
    private EmployeeStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlEmployeeStore(database).createTableIfMissing();
    }

    @AfterEach
    void removeEmployees() {
        database.update("DELETE FROM employees WHERE employee_id IN (?, ?)", luis.id(), ana.id());
    }

    @Test
    void addsEmployeesAndFindsThem() {
        assertThat(store.add(luis)).isTrue();
        assertThat(store.add(ana)).isTrue();

        assertThat(store.find(luis.id())).contains(luis);
        assertThat(store.find("missing")).isEmpty();
        assertThat(store.findAll()).containsSubsequence(ana, luis);
    }

    @Test
    void deactivatingKeepsTheEmployeeAndTheCode() {
        assertThat(store.hasCode(luis.code())).isFalse();
        store.add(luis);

        store.deactivate(luis.id());

        assertThat(store.find(luis.id()).orElseThrow().active()).isFalse();
        assertThat(store.hasCode(luis.code())).isTrue();
    }

    @Test
    void aRepeatedCodeIsNotAdded() {
        store.add(luis);

        assertThat(store.add(new Employee(ana.id(), luis.code(), "Ana", "office", "account-1", true))).isFalse();
        assertThat(store.find(ana.id())).isEmpty();
    }
}
