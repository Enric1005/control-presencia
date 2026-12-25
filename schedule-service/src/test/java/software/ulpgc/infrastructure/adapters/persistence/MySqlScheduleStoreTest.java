package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.infrastructure.adapters.ScheduleExamples;
import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.ports.ScheduleStore;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleDeserializer;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlScheduleStore;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlScheduleStoreTest {
    private final MySqlDatabase database = TestDatabase.connect();
    private final SavedSchedule office = new SavedSchedule(UUID.randomUUID().toString(), "Oficina", ScheduleExamples.officeData);
    private final SavedSchedule restaurant = new SavedSchedule(UUID.randomUUID().toString(), "Restaurante", ScheduleExamples.restaurantData);
    private final SavedSchedule hospital = new SavedSchedule(UUID.randomUUID().toString(), "Hospital", ScheduleExamples.hospitalData);
    private ScheduleStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlScheduleStore(database).createTableIfMissing();
        store.add(office);
        store.add(restaurant);
        store.add(hospital);
    }

    @AfterEach
    void removeSchedules() {
        database.update("DELETE FROM schedules WHERE schedule_id IN (?, ?, ?)", office.id(), restaurant.id(), hospital.id());
    }

    @Test
    void theThreeTypesAreReadAsTheyWereSaved() {
        assertThat(readAgain(office)).isEqualTo(ScheduleExamples.office);
        assertThat(readAgain(restaurant)).isEqualTo(ScheduleExamples.restaurant);
        assertThat(readAgain(hospital)).isEqualTo(ScheduleExamples.hospital);
    }

    @Test
    void findsAllOrderedByName() {
        assertThat(store.findAll()).extracting(SavedSchedule::id).containsSubsequence(hospital.id(), office.id(), restaurant.id());
        assertThat(store.find("missing")).isEmpty();
    }

    private Schedule readAgain(SavedSchedule schedule) {
        return new JsonScheduleDeserializer().deserialize(store.find(schedule.id()).orElseThrow().data()).orElseThrow();
    }
}
