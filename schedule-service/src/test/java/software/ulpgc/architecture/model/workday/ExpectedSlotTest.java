package software.ulpgc.architecture.model.workday;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ExpectedSlotTest {

    @Test
    void slotsThatShareSomeTimeOverlap() {
        assertThat(between(8, 15).overlaps(between(14, 20))).isTrue();
    }

    @Test
    void overlappingIsTheSameInBothDirections() {
        assertThat(between(14, 20).overlaps(between(8, 15))).isTrue();
    }

    @Test
    void aSlotInsideAnotherOverlapsIt() {
        assertThat(between(8, 20).overlaps(between(10, 12))).isTrue();
        assertThat(between(10, 12).overlaps(between(8, 20))).isTrue();
    }

    @Test
    void slotsThatOnlyTouchDoNotOverlap() {
        assertThat(between(8, 15).overlaps(between(15, 20))).isFalse();
        assertThat(between(15, 20).overlaps(between(8, 15))).isFalse();
    }

    @Test
    void separateSlotsDoNotOverlap() {
        assertThat(between(8, 10).overlaps(between(12, 14))).isFalse();
    }

    @Test
    void aSlotOverlapsItself() {
        assertThat(between(8, 15).overlaps(between(8, 15))).isTrue();
    }

    private ExpectedSlot between(int startHour, int endHour) {
        return new ExpectedSlot(at(startHour), at(endHour));
    }

    private Instant at(int hour) {
        return Instant.parse("2027-05-03T00:00:00Z").plusSeconds(hour * 3600L);
    }
}
