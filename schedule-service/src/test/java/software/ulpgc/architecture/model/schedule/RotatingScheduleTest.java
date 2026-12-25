package software.ulpgc.architecture.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.RotatingSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.ShiftDay;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RotatingScheduleTest {
    private static final TimeSlot morning = new TimeSlot(LocalTime.of(7, 0), LocalTime.of(15, 0));
    private static final TimeSlot afternoon = new TimeSlot(LocalTime.of(15, 0), LocalTime.of(23, 0));
    private static final TimeSlot night = new TimeSlot(LocalTime.of(23, 0), LocalTime.of(7, 0));
    private static final LocalDate assignedFrom = LocalDate.of(2027, 5, 3);
    private final Schedule hospital = new RotatingSchedule(List.of(
            ShiftDay.working(morning), ShiftDay.working(morning),
            ShiftDay.working(afternoon), ShiftDay.working(afternoon),
            ShiftDay.working(night), ShiftDay.working(night),
            ShiftDay.free(), ShiftDay.free()), true);

    @Test
    void theFirstDayOfTheAssignmentIsTheFirstDayOfTheCycle() {
        assertThat(hospital.slotsOn(assignedFrom, assignedFrom)).containsExactly(morning);
    }

    @Test
    void followsTheCycleDayByDay() {
        assertThat(hospital.slotsOn(LocalDate.of(2027, 5, 5), assignedFrom)).containsExactly(afternoon);
        assertThat(hospital.slotsOn(LocalDate.of(2027, 5, 7), assignedFrom)).containsExactly(night);
    }

    @Test
    void aFreeDayOfTheCycleHasNoSlots() {
        assertThat(hospital.slotsOn(LocalDate.of(2027, 5, 9), assignedFrom)).isEmpty();
        assertThat(hospital.slotsOn(LocalDate.of(2027, 5, 10), assignedFrom)).isEmpty();
    }

    @Test
    void startsAgainWhenTheCycleEnds() {
        assertThat(hospital.slotsOn(LocalDate.of(2027, 5, 11), assignedFrom)).containsExactly(morning);
        assertThat(hospital.slotsOn(LocalDate.of(2027, 5, 19), assignedFrom)).containsExactly(morning);
    }

    @Test
    void aDayBeforeTheAssignmentCountsBackwards() {
        assertThat(hospital.slotsOn(LocalDate.of(2027, 5, 2), assignedFrom)).isEmpty();
        assertThat(hospital.slotsOn(LocalDate.of(2027, 4, 29), assignedFrom)).containsExactly(night);
    }

    @Test
    void theCycleKeepsGoingAcrossMonthsAndYears() {
        LocalDate eightyDaysLater = assignedFrom.plusDays(80);
        assertThat(hospital.slotsOn(eightyDaysLater, assignedFrom)).containsExactly(morning);
        assertThat(hospital.slotsOn(assignedFrom.plusDays(365), assignedFrom)).containsExactly(night);
    }

    @Test
    void saysWhetherItWorksOnHolidays() {
        assertThat(hospital.worksOnHolidays()).isTrue();
    }

    @Test
    void needsAtLeastOneDayInTheCycle() {
        assertThatThrownBy(() -> new RotatingSchedule(List.of(), true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(RotatingSchedule.emptyCycleReason);
    }

    @Test
    void changingTheOriginalCycleDoesNotChangeTheSchedule() {
        List<ShiftDay> cycle = new ArrayList<>(List.of(ShiftDay.working(morning), ShiftDay.free()));
        Schedule schedule = new RotatingSchedule(cycle, false);
        cycle.set(0, ShiftDay.free());
        assertThat(schedule.slotsOn(assignedFrom, assignedFrom)).containsExactly(morning);
    }
}
