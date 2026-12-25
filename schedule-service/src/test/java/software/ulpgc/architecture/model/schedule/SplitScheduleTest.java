package software.ulpgc.architecture.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.SplitSchedule;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.TUESDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SplitScheduleTest {
    private static final TimeSlot lunch = new TimeSlot(LocalTime.of(12, 0), LocalTime.of(16, 0));
    private static final TimeSlot dinner = new TimeSlot(LocalTime.of(20, 0), LocalTime.of(0, 0));
    private static final LocalDate assignedFrom = LocalDate.of(2027, 5, 1);
    private static final LocalDate monday = LocalDate.of(2027, 5, 3);
    private static final LocalDate tuesday = LocalDate.of(2027, 5, 4);
    private static final LocalDate sunday = LocalDate.of(2027, 5, 9);
    private final Schedule restaurant = new SplitSchedule(EnumSet.range(TUESDAY, SUNDAY), List.of(lunch, dinner), true);

    @Test
    void aWorkingDayHasBothSlotsInOrder() {
        assertThat(restaurant.slotsOn(tuesday, assignedFrom)).containsExactly(lunch, dinner);
        assertThat(restaurant.slotsOn(sunday, assignedFrom)).containsExactly(lunch, dinner);
    }

    @Test
    void theDayOffIsFree() {
        assertThat(restaurant.slotsOn(monday, assignedFrom)).isEmpty();
    }

    @Test
    void saysWhetherItWorksOnHolidays() {
        assertThat(restaurant.worksOnHolidays()).isTrue();
    }

    @Test
    void changingTheOriginalSlotsDoesNotChangeTheSchedule() {
        List<TimeSlot> slots = new ArrayList<>(List.of(lunch, dinner));
        Schedule schedule = new SplitSchedule(Set.of(TUESDAY), slots, false);
        slots.clear();
        assertThat(schedule.slotsOn(tuesday, assignedFrom)).containsExactly(lunch, dinner);
    }

    @Test
    void theReturnedSlotsCannotBeChanged() {
        assertThatThrownBy(() -> restaurant.slotsOn(tuesday, assignedFrom).add(lunch))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void changingTheOriginalDaysDoesNotChangeTheSchedule() {
        Set<DayOfWeek> days = EnumSet.of(TUESDAY);
        Schedule schedule = new SplitSchedule(days, List.of(lunch, dinner), false);
        days.add(DayOfWeek.MONDAY);
        assertThat(schedule.slotsOn(monday, assignedFrom)).isEmpty();
    }

    @Test
    void needsAtLeastTwoSlots() {
        assertThatThrownBy(() -> new SplitSchedule(Set.of(TUESDAY), List.of(lunch), false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(SplitSchedule.tooFewSlotsReason);
    }

    @Test
    void rejectsSlotsThatOverlap() {
        TimeSlot afternoon = new TimeSlot(LocalTime.of(15, 0), LocalTime.of(18, 0));
        assertThatThrownBy(() -> new SplitSchedule(Set.of(TUESDAY), List.of(lunch, afternoon), false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(SplitSchedule.unorderedSlotsReason);
    }

    @Test
    void rejectsSlotsOutOfOrder() {
        assertThatThrownBy(() -> new SplitSchedule(Set.of(TUESDAY), List.of(dinner, lunch), false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(SplitSchedule.unorderedSlotsReason);
    }

    @Test
    void acceptsASlotStartingJustWhenThePreviousEnds() {
        TimeSlot afternoon = new TimeSlot(LocalTime.of(16, 0), LocalTime.of(18, 0));
        Schedule schedule = new SplitSchedule(Set.of(TUESDAY), List.of(lunch, afternoon), false);
        assertThat(schedule.slotsOn(tuesday, assignedFrom)).containsExactly(lunch, afternoon);
    }
}
