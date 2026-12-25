package software.ulpgc.architecture.model.assignment;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.AssignmentRequest;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AssignmentRequestTest {
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);

    @Test
    void isForAnEmployeeOrATeamButNotBoth() {
        assertThat(request(Optional.of("ana"), Optional.empty(), Optional.empty()).isForAnEmployeeOrATeam()).isTrue();
        assertThat(request(Optional.empty(), Optional.of("bar"), Optional.empty()).isForAnEmployeeOrATeam()).isTrue();
        assertThat(request(Optional.of("ana"), Optional.of("bar"), Optional.empty()).isForAnEmployeeOrATeam()).isFalse();
        assertThat(request(Optional.empty(), Optional.empty(), Optional.empty()).isForAnEmployeeOrATeam()).isFalse();
    }

    @Test
    void canEndTheDayItStartsButNotBefore() {
        assertThat(endingOn(mayFirst).hasValidDates()).isTrue();
        assertThat(endingOn(mayFirst.minusDays(1)).hasValidDates()).isFalse();
    }

    @Test
    void becomesAnAssignment() {
        assertThat(endingOn(mayFirst).toAssignment()).isEqualTo(Assignment.forEmployee("office", "ana", mayFirst, Optional.of(mayFirst)));
    }

    private AssignmentRequest endingOn(LocalDate to) {
        return request(Optional.of("ana"), Optional.empty(), Optional.of(to));
    }

    private AssignmentRequest request(Optional<String> employeeId, Optional<String> teamId, Optional<LocalDate> to) {
        return new AssignmentRequest("office", employeeId, teamId, mayFirst, to);
    }
}
