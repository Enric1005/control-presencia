package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.ports.HolidayStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlHolidayStore;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlHolidayStoreTest {
    private static final Holiday newYear = new Holiday(LocalDate.of(2027, 1, 1), "Año Nuevo");
    private static final Holiday lastDay = new Holiday(LocalDate.of(2027, 12, 31), "Fin de año");
    private final MySqlDatabase database = TestDatabase.connect();
    private final String office = UUID.randomUUID().toString();
    private final String hospital = UUID.randomUUID().toString();
    private HolidayStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlHolidayStore(database).createTableIfMissing();
    }

    @AfterEach
    void removeHolidays() {
        database.update("DELETE FROM holidays WHERE center_id IN (?, ?)", office, hospital);
    }

    @Test
    void findsTheHolidaysOfAYearInOrder() {
        store.add(office, lastDay);
        store.add(office, newYear);
        store.add(office, new Holiday(LocalDate.of(2028, 1, 1), "Año Nuevo"));

        assertThat(store.findByYear(office, 2027)).containsExactly(newYear, lastDay);
    }

    @Test
    void aRepeatedDayIsNotAddedButAnotherCenterCanHaveIt() {
        assertThat(store.add(office, newYear)).isTrue();
        assertThat(store.add(office, new Holiday(newYear.date(), "Otro"))).isFalse();
        assertThat(store.add(hospital, newYear)).isTrue();
        assertThat(store.findByYear(office, 2027)).containsExactly(newYear);
    }

    @Test
    void removesOnlyTheHolidayOfThatCenter() {
        store.add(office, newYear);
        store.add(hospital, newYear);

        store.remove(office, newYear.date());

        assertThat(store.findByYear(office, 2027)).isEmpty();
        assertThat(store.findByYear(hospital, 2027)).containsExactly(newYear);
    }
}
