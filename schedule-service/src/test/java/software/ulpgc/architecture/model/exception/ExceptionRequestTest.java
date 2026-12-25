package software.ulpgc.architecture.model.exception;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.ExceptionRequest;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionRequestTest {
    private static final LocalDate first = LocalDate.of(2027, 8, 1);

    @Test
    void theReasonHasBetween1And200Characters() {
        assertThat(because("a".repeat(200)).hasValidReason()).isTrue();
        assertThat(because("a".repeat(201)).hasValidReason()).isFalse();
        assertThat(because(" ").hasValidReason()).isFalse();
    }

    @Test
    void canEndTheDayItStartsButNotBefore() {
        assertThat(endingOn(first).hasValidDates()).isTrue();
        assertThat(endingOn(first.minusDays(1)).hasValidDates()).isFalse();
    }

    @Test
    void theSlotsAreInOrderAndDoNotOverlap() {
        assertThat(with(List.of()).hasValidSlots()).isTrue();
        assertThat(with(List.of(slot(8, 12), slot(12, 15))).hasValidSlots()).isTrue();
        assertThat(with(List.of(slot(8, 12), slot(11, 15))).hasValidSlots()).isFalse();
        assertThat(with(List.of(slot(16, 20), slot(8, 12))).hasValidSlots()).isFalse();
    }

    @Test
    void becomesAnException() {
        assertThat(endingOn(first).toException()).isEqualTo(new ScheduleException("ana", first, first, "Viaje", List.of()));
    }

    private static ExceptionRequest because(String reason) {
        return new ExceptionRequest("ana", first, first, reason, List.of());
    }

    private static ExceptionRequest endingOn(LocalDate to) {
        return new ExceptionRequest("ana", first, to, "Viaje", List.of());
    }

    private static ExceptionRequest with(List<TimeSlot> slots) {
        return new ExceptionRequest("ana", first, first, "Viaje", slots);
    }

    private static TimeSlot slot(int start, int end) {
        return new TimeSlot(LocalTime.of(start, 0), LocalTime.of(end, 0));
    }
}
