package software.ulpgc.architecture.model.guard;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.guard.Guard;
import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GuardTest {
    private static final String nurse = "employee-1";
    private static final Instant saturdayNine = Instant.parse("2027-05-08T08:00:00Z");
    private static final Instant sundayNine = Instant.parse("2027-05-09T08:00:00Z");

    @Test
    void aGuardOfExactlyTwentyFourHoursIsValid() {
        Guard guard = new Guard(nurse, saturdayNine, sundayNine);
        assertThat(guard.slot()).isEqualTo(new ExpectedSlot(saturdayNine, sundayNine));
    }

    @Test
    void aGuardOfTwentyFourHoursAndOneMinuteIsTooLong() {
        assertThatThrownBy(() -> new Guard(nurse, saturdayNine, sundayNine.plusSeconds(60)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(Guard.tooLongReason);
    }

    @Test
    void aGuardMustEndAfterItStarts() {
        assertThatThrownBy(() -> new Guard(nurse, sundayNine, saturdayNine))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(Guard.endBeforeStartReason);
    }

    @Test
    void aGuardCannotEndWhenItStarts() {
        assertThatThrownBy(() -> new Guard(nurse, saturdayNine, saturdayNine))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(Guard.endBeforeStartReason);
    }

    @Test
    void guardsThatShareTimeOverlap() {
        Guard weekend = new Guard(nurse, saturdayNine, sundayNine);
        Guard sundayMorning = new Guard(nurse, sundayNine.minusSeconds(3600), sundayNine.plusSeconds(3600));
        assertThat(weekend.overlaps(sundayMorning)).isTrue();
        assertThat(sundayMorning.overlaps(weekend)).isTrue();
    }

    @Test
    void consecutiveGuardsDoNotOverlap() {
        Guard weekend = new Guard(nurse, saturdayNine, sundayNine);
        Guard next = new Guard(nurse, sundayNine, sundayNine.plusSeconds(3600));
        assertThat(weekend.overlaps(next)).isFalse();
    }
}
