package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.TeamMembership;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TeamMembershipTest {
    private static final LocalDate lastDay = LocalDate.of(2027, 5, 31);
    private final TeamMembership open = new TeamMembership("1", "ana", "kitchen", LocalDate.of(2027, 1, 10), Optional.empty());

    @Test
    void endingReturnsAnotherMembershipWithTheLastDay() {
        assertThat(open.endingOn(lastDay))
                .isEqualTo(new TeamMembership("1", "ana", "kitchen", LocalDate.of(2027, 1, 10), Optional.of(lastDay)));
        assertThat(open.to()).isEmpty();
    }

    @Test
    void reachesItsLastDayButNotTheNext() {
        assertThat(open.reaches(lastDay)).isTrue();
        assertThat(open.endingOn(lastDay).reaches(lastDay)).isTrue();
        assertThat(open.endingOn(lastDay).reaches(lastDay.plusDays(1))).isFalse();
    }
}
