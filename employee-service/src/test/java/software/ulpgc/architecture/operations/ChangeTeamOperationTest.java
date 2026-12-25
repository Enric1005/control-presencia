package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.model.TeamChange;
import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.operations.ChangeTeamOperation;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamStore;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ChangeTeamOperationTest {
    private static final Instant halfPastMidnightInMadrid = Instant.parse("2027-06-01T22:30:00Z");
    private static final LocalDate today = LocalDate.of(2027, 6, 1);
    private static final TeamMembership kitchen = new TeamMembership("old", "ana", "kitchen", LocalDate.of(2027, 1, 10), Optional.empty());
    private final EmployeeStore employees = new InMemoryEmployeeStore();
    private final TeamStore teams = new InMemoryTeamStore();
    private final InMemoryTeamMembershipStore memberships = new InMemoryTeamMembershipStore();

    @BeforeEach
    void addEmployeeAndTeams() {
        employees.add(new Employee("ana", "000123", "Ana", "office", "account-1", true));
        teams.add(new Team("kitchen", "Cocina"));
        teams.add(new Team("bar", "Barra"));
    }

    @Test
    void theFirstTeamCanStartInThePast() {
        assertThat(change("bar", today.minusYears(1))).isEqualTo(Operation.Output.noContent());
        assertThat(memberships.all()).containsExactly(newMembershipFrom(today.minusYears(1)));
    }

    @Test
    void changingTeamEndsThePreviousOneTheDayBefore() {
        memberships.save(kitchen);

        assertThat(change("bar", today)).isEqualTo(Operation.Output.noContent());
        assertThat(memberships.all()).containsExactly(kitchen.endingOn(today.minusDays(1)), newMembershipFrom(today));
    }

    @Test
    void withoutATeamOnlyThePreviousOneEnds() {
        memberships.save(kitchen);

        assertThat(change(Optional.of(new TeamChange(Optional.empty(), today)), "ana", "MANAGER")).isEqualTo(Operation.Output.noContent());
        assertThat(memberships.all()).containsExactly(kitchen.endingOn(today.minusDays(1)));
    }

    @Test
    void anAlreadyEndedTeamKeepsItsLastDay() {
        memberships.save(kitchen.endingOn(today.minusDays(10)));

        change("bar", today);

        assertThat(memberships.all()).containsExactly(kitchen.endingOn(today.minusDays(10)), newMembershipFrom(today));
    }

    @Test
    void aChangeCannotStartBeforeToday() {
        memberships.save(kitchen);

        assertUnchanged(change("bar", today.minusDays(1)), Operation.Output.badRequest(ChangeTeamOperation.pastReason));
    }

    @Test
    void aChangeMustStartAfterTheLastOne() {
        memberships.save(new TeamMembership("old", "ana", "kitchen", today.plusDays(10), Optional.empty()));

        assertThat(change("bar", today.plusDays(9))).isEqualTo(Operation.Output.conflict(ChangeTeamOperation.laterChangeReason));
        assertThat(change("bar", today.plusDays(10))).isEqualTo(Operation.Output.conflict(ChangeTeamOperation.laterChangeReason));
        assertThat(change("bar", today.plusDays(11))).isEqualTo(Operation.Output.noContent());
    }

    @Test
    void rejectsAnUnknownTeamOrEmployeeAndMissingData() {
        memberships.save(kitchen);

        assertUnchanged(change("missing", today), Operation.Output.badRequest(ChangeTeamOperation.teamReason));
        assertUnchanged(change(Optional.of(new TeamChange(Optional.of("bar"), today)), "missing", "MANAGER"),
                Operation.Output.notFound(ChangeTeamOperation.notFoundReason));
        assertUnchanged(change(Optional.empty(), "ana", "MANAGER"), Operation.Output.badRequest(ChangeTeamOperation.missingReason));
    }

    @Test
    void anEmployeeCannotChangeTeams() {
        memberships.save(kitchen);

        assertUnchanged(change(Optional.of(new TeamChange(Optional.of("bar"), today)), "ana", "EMPLOYEE"),
                Operation.Output.forbidden(ChangeTeamOperation.managerReason));
    }

    private void assertUnchanged(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(memberships.all()).containsExactly(kitchen);
    }

    private static TeamMembership newMembershipFrom(LocalDate date) {
        return new TeamMembership("new", "ana", "bar", date, Optional.empty());
    }

    private Operation.Output change(String teamId, LocalDate from) {
        return change(Optional.of(new TeamChange(Optional.of(teamId), from)), "ana", "MANAGER");
    }

    private Operation.Output change(Optional<TeamChange> request, String employeeId, String role) {
        return new ChangeTeamOperation(body -> request, employees, () -> halfPastMidnightInMadrid, new FakeCenterDirectory("office"),
                memberships, teams, () -> "new")
                .execute(new FakeInput("", Map.of("id", employeeId), Map.of(), Map.of("X-Role", role)));
    }
}
