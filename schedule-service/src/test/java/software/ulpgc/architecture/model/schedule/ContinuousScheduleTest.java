package software.ulpgc.architecture.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContinuousScheduleTest {
    private static final TimeSlot officeHours = new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0));
    private static final LocalDate assignedFrom = LocalDate.of(2027, 5, 1);
    private static final LocalDate monday = LocalDate.of(2027, 5, 3);
    private static final LocalDate friday = LocalDate.of(2027, 5, 7);
    private static final LocalDate saturday = LocalDate.of(2027, 5, 8);
    private static final LocalDate sunday = LocalDate.of(2027, 5, 9);
    private final Schedule office = new ContinuousSchedule(EnumSet.range(MONDAY, FRIDAY), officeHours, false);

    @Test
    void anOfficeDayHasItsSlot() {
        assertThat(office.slotsOn(monday, assignedFrom)).containsExactly(officeHours);
        assertThat(office.slotsOn(friday, assignedFrom)).containsExactly(officeHours);
    }

    @Test
    void theWeekendIsFree() {
        assertThat(office.slotsOn(saturday, assignedFrom)).isEmpty();
        assertThat(office.slotsOn(sunday, assignedFrom)).isEmpty();
    }

    @Test
    void theAssignmentDateDoesNotChangeTheSlots() {
        assertThat(office.slotsOn(monday, monday)).containsExactly(officeHours);
    }

    @Test
    void saysWhetherItWorksOnHolidays() {
        assertThat(office.worksOnHolidays()).isFalse();
        assertThat(new ContinuousSchedule(Set.of(MONDAY), officeHours, true).worksOnHolidays()).isTrue();
    }

    @Test
    void changingTheOriginalDaysDoesNotChangeTheSchedule() {
        Set<DayOfWeek> days = new HashSet<>(Set.of(MONDAY));
        Schedule schedule = new ContinuousSchedule(days, officeHours, false);
        days.add(DayOfWeek.SATURDAY);
        assertThat(schedule.slotsOn(saturday, assignedFrom)).isEmpty();
    }

    @Test
    void theReturnedSlotsCannotBeChanged() {
        assertThatThrownBy(() -> office.slotsOn(monday, assignedFrom).add(officeHours))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
