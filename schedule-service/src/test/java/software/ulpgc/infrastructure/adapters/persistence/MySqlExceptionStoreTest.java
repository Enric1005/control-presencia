package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlExceptionStore;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlExceptionStoreTest {
    private static final LocalDate day = LocalDate.of(2027, 8, 1);
    private static final TimeSlot evening = new TimeSlot(LocalTime.of(20, 0), LocalTime.MIDNIGHT);
    private final MySqlDatabase database = TestDatabase.connect();
    private final String employee = UUID.randomUUID().toString();
    private final SavedException second = new SavedException(UUID.randomUUID().toString(), new ScheduleException(employee, day.plusDays(1), day.plusDays(2), "Turno", List.of(evening)));
    private final SavedException first = new SavedException(UUID.randomUUID().toString(), new ScheduleException(employee, day, day, "Día libre", List.of()));
    private ExceptionStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlExceptionStore(database).createTableIfMissing();
        store.add(second);
        store.add(first);
    }

    @AfterEach
    void removeExceptions() {
        database.update("DELETE FROM exceptions WHERE employee_id = ?", employee);
    }

    @Test
    void findsThemAsTheyWereSavedAndInOrder() {
        assertThat(store.findOf(employee)).containsExactly(first, second);
        assertThat(store.findOf("missing")).isEmpty();
        assertThat(store.findAll()).contains(first, second);
        assertThat(store.find(second.id())).contains(second);
    }

    @Test
    void removesOnlyOne() {
        store.remove(first.id());

        assertThat(store.findOf(employee)).containsExactly(second);
        assertThat(store.find(first.id())).isEmpty();
    }
}
