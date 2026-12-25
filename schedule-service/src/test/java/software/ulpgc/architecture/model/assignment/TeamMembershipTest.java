package software.ulpgc.architecture.model.assignment;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TeamMembershipTest {
    private static final LocalDate first = LocalDate.of(2027, 3, 1);
    private static final LocalDate last = LocalDate.of(2027, 3, 14);
    private final TeamMembership kitchen = new TeamMembership("kitchen", first, Optional.of(last));

    @Test
    void isActiveFromTheFirstToTheLastDay() {
        assertThat(kitchen.isActiveOn(first)).isTrue();
        assertThat(kitchen.isActiveOn(last)).isTrue();
        assertThat(kitchen.isActiveOn(first.minusDays(1))).isFalse();
        assertThat(kitchen.isActiveOn(last.plusDays(1))).isFalse();
    }

    @Test
    void withoutAnEndItIsStillActive() {
        assertThat(new TeamMembership("kitchen", first, Optional.empty()).isActiveOn(last.plusYears(5))).isTrue();
    }
}
