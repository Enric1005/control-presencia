package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.PunchWindow;
import software.ulpgc.presence.architecture.model.WorkdaySlot;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PunchWindowTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private static final WorkdaySlot lunch = slot("2027-05-03T12:00", "2027-05-03T16:00");
    private static final WorkdaySlot dinner = slot("2027-05-03T20:00", "2027-05-04T00:00");
    private static final WorkdaySlot saturdayNight = slot("2027-05-08T23:00", "2027-05-09T07:00");
    private final PunchWindow restaurant = new PunchWindow(List.of(lunch, dinner));

    @Test
    void opensExactlySixtyMinutesBefore() {
        assertThat(restaurant.slotAt(at("2027-05-03T10:59"))).isEmpty();
        assertThat(restaurant.slotAt(at("2027-05-03T11:00"))).contains(lunch);
    }

    @Test
    void closesWhenTheSlotEnds() {
        assertThat(restaurant.slotAt(at("2027-05-03T15:59"))).contains(lunch);
        assertThat(restaurant.slotAt(at("2027-05-03T16:00"))).isEmpty();
    }

    @Test
    void eachPartOfASplitDayHasItsOwnWindow() {
        assertThat(restaurant.slotAt(at("2027-05-03T18:59"))).isEmpty();
        assertThat(restaurant.slotAt(at("2027-05-03T19:00"))).contains(dinner);
        assertThat(restaurant.slotAt(at("2027-05-03T23:59"))).contains(dinner);
        assertThat(restaurant.slotAt(at("2027-05-04T00:00"))).isEmpty();
    }

    @Test
    void afterMidnightTheNightShiftStillBelongsToTheDayBefore() {
        WorkdaySlot sundayNight = slot("2027-05-09T23:00", "2027-05-10T07:00");
        PunchWindow hospital = new PunchWindow(List.of(saturdayNight, sundayNight));

        assertThat(hospital.slotAt(at("2027-05-09T01:00"))).contains(saturdayNight);
        assertThat(saturdayNight.workdayDate()).isEqualTo(LocalDate.of(2027, 5, 8));
        assertThat(hospital.slotAt(at("2027-05-09T07:00"))).isEmpty();
        assertThat(hospital.slotAt(at("2027-05-09T22:00"))).contains(sundayNight);
    }

    @Test
    void whenTwoSlotsFitItChoosesTheOneStartingClosest() {
        WorkdaySlot early = slot("2027-05-03T08:00", "2027-05-03T09:00");
        WorkdaySlot late = slot("2027-05-03T09:30", "2027-05-03T12:00");
        PunchWindow window = new PunchWindow(List.of(early, late));

        assertThat(window.slotAt(at("2027-05-03T08:35"))).contains(early);
        assertThat(window.slotAt(at("2027-05-03T08:50"))).contains(late);
    }

    @Test
    void theClockChangeDoesNotMoveTheSixtyMinutes() {
        WorkdaySlot afterTheChange = slot("2027-03-28T02:30", "2027-03-28T08:00");
        PunchWindow window = new PunchWindow(List.of(afterTheChange));

        assertThat(window.slotAt(at("2027-03-28T00:29"))).isEmpty();
        assertThat(window.slotAt(at("2027-03-28T00:30"))).contains(afterTheChange);
    }

    @Test
    void withoutSlotsNobodyCanEnter() {
        assertThat(new PunchWindow(List.of()).slotAt(at("2027-05-03T12:00"))).isEmpty();
    }

    @Test
    void changingTheOriginalSlotsDoesNotChangeTheWindow() {
        List<WorkdaySlot> slots = new ArrayList<>(List.of(lunch));
        PunchWindow window = new PunchWindow(slots);
        slots.clear();
        assertThat(window.slots()).containsExactly(lunch);
    }

    private static WorkdaySlot slot(String start, String end) {
        return new WorkdaySlot(LocalDateTime.parse(start).toLocalDate(), at(start), at(end), at(end), at(end));
    }

    private static Instant at(String localTime) {
        return LocalDateTime.parse(localTime).atZone(canary).toInstant();
    }
}
