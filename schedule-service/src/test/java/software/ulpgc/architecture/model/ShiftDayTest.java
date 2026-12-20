package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.ShiftDay;
import software.ulpgc.presence.architecture.model.TimeSlot;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class ShiftDayTest {
    private static final TimeSlot morning = new TimeSlot(LocalTime.of(7, 0), LocalTime.of(15, 0));

    @Test
    void aWorkingDayHasItsShift() {
        assertThat(ShiftDay.working(morning).slots()).containsExactly(morning);
    }

    @Test
    void aFreeDayHasNoShift() {
        assertThat(ShiftDay.free().slots()).isEmpty();
    }
}
