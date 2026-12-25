package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.ExitLimits;
import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;
import software.ulpgc.presence.architecture.model.workday.WorkdaySlot;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ExitLimitsTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private static final LocalDate tuesday = LocalDate.of(2027, 5, 4);
    private static final LocalDate fallBackSaturday = LocalDate.of(2027, 10, 30);

    @Test
    void anOfficeClosesItsExitAtTheClosingTime() {
        WorkdaySlot slot = limitsClosingAt(16, 0).limit(List.of(slot(8, 15, tuesday))).getFirst();
        assertThat(slot.exitAt()).isEqualTo(at("2027-05-04T15:00:00Z"));
        assertThat(slot.closeAt()).isEqualTo(at("2027-05-04T15:00:00Z"));
    }

    @Test
    void closingJustWhenTheSlotEndsCountsAsTheClosing() {
        WorkdaySlot slot = limitsClosingAt(15, 0).limit(List.of(slot(8, 15, tuesday))).getFirst();
        assertThat(slot.exitAt()).isEqualTo(slot.endsAt());
    }

    @Test
    void aClosingBeforeTheEndMovesToTheNextDay() {
        WorkdaySlot dinner = limitsClosingAt(0, 30).limit(List.of(slot(20, 0, tuesday))).getFirst();
        assertThat(dinner.exitAt()).isEqualTo(at("2027-05-04T23:30:00Z"));
        assertThat(dinner.closeAt()).isEqualTo(at("2027-05-04T23:30:00Z"));
    }

    @Test
    void theNextSlotCutsTheExitTenMinutesBeforeItStarts() {
        List<WorkdaySlot> restaurant = limitsClosingAt(0, 30).limit(List.of(slot(12, 16, tuesday), slot(20, 0, tuesday)));
        assertThat(restaurant.get(0).exitAt()).isEqualTo(at("2027-05-04T18:50:00Z"));
        assertThat(restaurant.get(0).closeAt()).isEqualTo(at("2027-05-04T18:50:00Z"));
        assertThat(restaurant.get(1).exitAt()).isEqualTo(at("2027-05-04T23:30:00Z"));
    }

    @Test
    void withoutClosingTheExitIsTheEndAndItClosesFourHoursLater() {
        WorkdaySlot night = noClosing().limit(List.of(slot(23, 7, tuesday))).getFirst();
        assertThat(night.exitAt()).isEqualTo(at("2027-05-05T06:00:00Z"));
        assertThat(night.closeAt()).isEqualTo(at("2027-05-05T10:00:00Z"));
    }

    @Test
    void theWaitIsCutByTheNextSlot() {
        List<WorkdaySlot> shifts = noClosing().limit(List.of(slot(7, 15, tuesday), slot(17, 23, tuesday)));
        assertThat(shifts.get(0).exitAt()).isEqualTo(at("2027-05-04T14:00:00Z"));
        assertThat(shifts.get(0).closeAt()).isEqualTo(at("2027-05-04T15:50:00Z"));
    }

    @Test
    void theExitIsNeverBeforeTheEndOfItsSlot() {
        ExpectedSlot morning = slot(7, 15, tuesday);
        ExpectedSlot guard = new ExpectedSlot(at("2027-05-04T14:05:00Z"), at("2027-05-04T20:00:00Z"));
        WorkdaySlot slot = noClosing().limit(List.of(morning, guard)).getFirst();
        assertThat(slot.exitAt()).isEqualTo(morning.endsAt());
        assertThat(slot.closeAt()).isEqualTo(morning.endsAt());
    }

    @Test
    void keepsTheStartAndTheEndOfEachSlot() {
        ExpectedSlot office = slot(8, 15, tuesday);
        WorkdaySlot slot = limitsClosingAt(16, 0).limit(List.of(office)).getFirst();
        assertThat(slot.startsAt()).isEqualTo(office.startsAt());
        assertThat(slot.endsAt()).isEqualTo(office.endsAt());
    }

    @Test
    void anEmptyWorkdayHasNoLimits() {
        assertThat(noClosing().limit(List.of())).isEmpty();
    }

    @Test
    void theClosingFollowsTheClocksWhenTheyGoBack() {
        WorkdaySlot night = limitsClosingAt(7, 30).limit(List.of(slot(23, 7, fallBackSaturday))).getFirst();
        assertThat(night.exitAt()).isEqualTo(at("2027-10-31T07:30:00Z"));
    }

    private ExitLimits limitsClosingAt(int hour, int minute) {
        return new ExitLimits(canary, Optional.of(LocalTime.of(hour, minute)));
    }

    private ExitLimits noClosing() {
        return new ExitLimits(canary, Optional.empty());
    }

    private ExpectedSlot slot(int startHour, int endHour, LocalDate date) {
        return new TimeSlot(LocalTime.of(startHour, 0), LocalTime.of(endHour, 0)).expectedOn(date, canary);
    }

    private Instant at(String instant) {
        return Instant.parse(instant);
    }
}
