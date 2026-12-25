package software.ulpgc.architecture.model.workday;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class TimeSlotTest {
    private static final ZoneId canary = ZoneId.of("Atlantic/Canary");
    private static final LocalDate summerMonday = LocalDate.of(2027, 5, 3);
    private static final LocalDate summerSaturday = LocalDate.of(2027, 5, 8);
    private static final LocalDate springForwardSaturday = LocalDate.of(2027, 3, 27);
    private static final LocalDate fallBackSaturday = LocalDate.of(2027, 10, 30);

    @Test
    void anOfficeSlotDoesNotCrossMidnight() {
        assertThat(slot(8, 15).crossesMidnight()).isFalse();
    }

    @Test
    void aNightShiftCrossesMidnight() {
        assertThat(slot(23, 7).crossesMidnight()).isTrue();
    }

    @Test
    void aSlotEndingAtMidnightCrossesMidnight() {
        assertThat(slot(20, 0).crossesMidnight()).isTrue();
    }

    @Test
    void anOfficeSlotStartsAndEndsOnTheSameDay() {
        assertThat(slot(8, 15).expectedOn(summerMonday, canary)).isEqualTo(new ExpectedSlot(
                Instant.parse("2027-05-03T07:00:00Z"),
                Instant.parse("2027-05-03T14:00:00Z")));
    }

    @Test
    void aNightShiftEndsTheNextMorning() {
        assertThat(slot(23, 7).expectedOn(summerSaturday, canary)).isEqualTo(new ExpectedSlot(
                Instant.parse("2027-05-08T22:00:00Z"),
                Instant.parse("2027-05-09T06:00:00Z")));
    }

    @Test
    void aSlotEndingAtMidnightEndsAtTheStartOfTheNextDay() {
        assertThat(slot(20, 0).expectedOn(summerSaturday, canary)).isEqualTo(new ExpectedSlot(
                Instant.parse("2027-05-08T19:00:00Z"),
                Instant.parse("2027-05-08T23:00:00Z")));
    }

    @Test
    void aNightShiftLastsSevenRealHoursWhenTheClocksGoForward() {
        assertThat(durationOf(slot(23, 7).expectedOn(springForwardSaturday, canary))).isEqualTo(Duration.ofHours(7));
    }

    @Test
    void aNightShiftLastsNineRealHoursWhenTheClocksGoBack() {
        assertThat(durationOf(slot(23, 7).expectedOn(fallBackSaturday, canary))).isEqualTo(Duration.ofHours(9));
    }

    private TimeSlot slot(int startHour, int endHour) {
        return new TimeSlot(LocalTime.of(startHour, 0), LocalTime.of(endHour, 0));
    }

    private Duration durationOf(ExpectedSlot slot) {
        return Duration.between(slot.startsAt(), slot.endsAt());
    }
}
