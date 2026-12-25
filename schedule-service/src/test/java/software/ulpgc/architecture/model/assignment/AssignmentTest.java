package software.ulpgc.architecture.model.assignment;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Assignment;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssignmentTest {
    private static final String office = "schedule-1";
    private static final String employee = "employee-1";
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);
    private static final LocalDate mayLast = LocalDate.of(2027, 5, 31);
    private final Assignment may = Assignment.forEmployee(office, employee, mayFirst, Optional.of(mayLast));

    @Test
    void anEmployeeAssignmentHasNoTeam() {
        assertThat(may.employeeId()).contains(employee);
        assertThat(may.teamId()).isEmpty();
    }

    @Test
    void aTeamAssignmentHasNoEmployee() {
        Assignment team = Assignment.forTeam(office, "team-1", mayFirst, Optional.empty());
        assertThat(team.teamId()).contains("team-1");
        assertThat(team.employeeId()).isEmpty();
    }

    @Test
    void isActiveOnTheFirstAndTheLastDay() {
        assertThat(may.isActiveOn(mayFirst)).isTrue();
        assertThat(may.isActiveOn(mayLast)).isTrue();
    }

    @Test
    void isNotActiveOutsideItsDates() {
        assertThat(may.isActiveOn(mayFirst.minusDays(1))).isFalse();
        assertThat(may.isActiveOn(mayLast.plusDays(1))).isFalse();
    }

    @Test
    void withoutAnEndItIsActiveForever() {
        Assignment forever = Assignment.forEmployee(office, employee, mayFirst, Optional.empty());
        assertThat(forever.isActiveOn(LocalDate.of(2030, 1, 1))).isTrue();
        assertThat(forever.isActiveOn(mayFirst.minusDays(1))).isFalse();
    }

    @Test
    void canLastASingleDay() {
        Assignment oneDay = Assignment.forEmployee(office, employee, mayFirst, Optional.of(mayFirst));
        assertThat(oneDay.isActiveOn(mayFirst)).isTrue();
    }

    @Test
    void cannotEndBeforeItStarts() {
        assertThatThrownBy(() -> Assignment.forEmployee(office, employee, mayLast, Optional.of(mayFirst)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(Assignment.endBeforeStartReason);
    }

    @Test
    void assignmentsSharingTheLastDayOverlap() {
        Assignment june = between(mayLast, LocalDate.of(2027, 6, 30));
        assertThat(may.overlaps(june)).isTrue();
        assertThat(june.overlaps(may)).isTrue();
    }

    @Test
    void consecutiveAssignmentsDoNotOverlap() {
        Assignment june = between(LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 30));
        assertThat(may.overlaps(june)).isFalse();
        assertThat(june.overlaps(may)).isFalse();
    }

    @Test
    void anAssignmentThatStartedEarlierOverlaps() {
        Assignment spring = between(LocalDate.of(2027, 4, 1), LocalDate.of(2027, 5, 10));
        assertThat(may.overlaps(spring)).isTrue();
    }

    @Test
    void anAssignmentInsideAnotherOverlaps() {
        Assignment week = between(LocalDate.of(2027, 5, 10), LocalDate.of(2027, 5, 16));
        assertThat(may.overlaps(week)).isTrue();
        assertThat(week.overlaps(may)).isTrue();
    }

    @Test
    void anAssignmentWithoutEndOverlapsAnyLaterOne() {
        Assignment forever = Assignment.forEmployee(office, employee, mayFirst, Optional.empty());
        Assignment august = between(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 31));
        assertThat(forever.overlaps(august)).isTrue();
        assertThat(august.overlaps(forever)).isTrue();
    }

    private Assignment between(LocalDate from, LocalDate to) {
        return Assignment.forEmployee(office, employee, from, Optional.of(to));
    }
}
