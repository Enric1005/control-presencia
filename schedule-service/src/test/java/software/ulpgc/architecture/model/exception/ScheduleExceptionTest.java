package software.ulpgc.architecture.model.exception;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScheduleExceptionTest {
    private static final String employee = "employee-1";
    private static final LocalDate first = LocalDate.of(2027, 8, 1);
    private static final LocalDate last = LocalDate.of(2027, 8, 15);
    private static final TimeSlot morning = new TimeSlot(LocalTime.of(7, 0), LocalTime.of(15, 0));
    private final ScheduleException holidays = new ScheduleException(employee, first, last, "Vacaciones", List.of());

    @Test
    void appliesOnTheFirstAndTheLastDay() {
        assertThat(holidays.appliesOn(first)).isTrue();
        assertThat(holidays.appliesOn(last)).isTrue();
    }

    @Test
    void appliesOnTheDaysInBetween() {
        assertThat(holidays.appliesOn(LocalDate.of(2027, 8, 8))).isTrue();
    }

    @Test
    void doesNotApplyOutsideItsDates() {
        assertThat(holidays.appliesOn(first.minusDays(1))).isFalse();
        assertThat(holidays.appliesOn(last.plusDays(1))).isFalse();
    }

    @Test
    void canLastASingleDay() {
        ScheduleException oneDay = new ScheduleException(employee, first, first, "Cambio de turno", List.of(morning));
        assertThat(oneDay.appliesOn(first)).isTrue();
        assertThat(oneDay.appliesOn(first.plusDays(1))).isFalse();
    }

    @Test
    void overlapsAnotherOnlyIfTheyShareADay() {
        ScheduleException lastDay = new ScheduleException(employee, last, last.plusDays(3), "Viaje", List.of());
        ScheduleException nextDay = new ScheduleException(employee, last.plusDays(1), last.plusDays(3), "Viaje", List.of());
        assertThat(holidays.overlaps(lastDay)).isTrue();
        assertThat(lastDay.overlaps(holidays)).isTrue();
        assertThat(holidays.overlaps(nextDay)).isFalse();
    }

    @Test
    void withoutSlotsItIsADayOff() {
        assertThat(holidays.isDayOff()).isTrue();
    }

    @Test
    void withSlotsItIsNotADayOff() {
        ScheduleException swap = new ScheduleException(employee, first, last, "Cambio de turno", List.of(morning));
        assertThat(swap.isDayOff()).isFalse();
    }

    @Test
    void cannotEndBeforeItStarts() {
        assertThatThrownBy(() -> new ScheduleException(employee, last, first, "Vacaciones", List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(ScheduleException.endBeforeStartReason);
    }

    @Test
    void changingTheOriginalSlotsDoesNotChangeTheException() {
        List<TimeSlot> slots = new ArrayList<>(List.of(morning));
        ScheduleException swap = new ScheduleException(employee, first, last, "Cambio de turno", slots);
        slots.clear();
        assertThat(swap.slots()).containsExactly(morning);
    }
}
