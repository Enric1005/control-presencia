package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.infrastructure.adapters.JsonTimeSlots;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonTimeSlotsTest {

    @Test
    void whatItWritesCanBeReadAgain() {
        List<TimeSlot> slots = List.of(new TimeSlot(LocalTime.of(12, 0), LocalTime.of(16, 30)),
                new TimeSlot(LocalTime.of(20, 0), LocalTime.MIDNIGHT));
        assertThat(JsonTimeSlots.slotsIn(JsonTimeSlots.jsonOf(slots))).isEqualTo(slots);
    }
}
