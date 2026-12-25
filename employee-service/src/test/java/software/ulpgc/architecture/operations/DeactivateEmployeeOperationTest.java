package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.operations.DeactivateEmployeeOperation;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class DeactivateEmployeeOperationTest {
    private static final Instant lastMinuteOfMayInTheCanaries = Instant.parse("2027-05-31T22:59:00Z");
    private static final LocalDate today = LocalDate.of(2027, 5, 31);
    private final EmployeeStore employees = new InMemoryEmployeeStore();
    private final FakeAccountDirectory accounts = new FakeAccountDirectory();
    private final InMemoryTeamMembershipStore memberships = new InMemoryTeamMembershipStore();

    @BeforeEach
    void addEmployee() {
        String accountId = accounts.create("ana@example.com", "password-1", "ana").accountId().orElseThrow();
        employees.add(new Employee("ana", "000123", "Ana", "office", accountId, true));
    }

    @Test
    void closesTheAccountAndKeepsTheEmployeeAsInactive() {
        assertThat(deactivate("ana", "MANAGER")).isEqualTo(Operation.Output.noContent());
        assertThat(accounts.open()).isEmpty();
        assertThat(employees.findAll()).containsExactly(new Employee("ana", "000123", "Ana", "office", "account-1", false));
    }

    @Test
    void theTeamEndsThatSameDay() {
        memberships.save(membership("ana", today.minusMonths(5)));

        deactivate("ana", "MANAGER");

        assertThat(memberships.all()).containsExactly(membership("ana", today.minusMonths(5)).endingOn(today));
    }

    @Test
    void laterTeamsAreForgottenAndOtherEmployeesKeepTheirs() {
        memberships.save(membership("ana", today.plusDays(1)));
        memberships.save(membership("luis", today.minusMonths(5)));

        deactivate("ana", "MANAGER");

        assertThat(memberships.all()).containsExactly(membership("luis", today.minusMonths(5)));
    }

    @Test
    void doingItTwiceChangesNothing() {
        deactivate("ana", "MANAGER");

        assertThat(deactivate("ana", "MANAGER")).isEqualTo(Operation.Output.noContent());
    }

    @Test
    void rejectsAnEmployeeOrAnUnknownId() {
        assertThat(deactivate("ana", "EMPLOYEE")).isEqualTo(Operation.Output.forbidden(DeactivateEmployeeOperation.managerReason));
        assertThat(deactivate("missing", "MANAGER")).isEqualTo(Operation.Output.notFound(DeactivateEmployeeOperation.notFoundReason));
        assertThat(accounts.open()).containsExactly("account-1");
    }

    private static TeamMembership membership(String employeeId, LocalDate from) {
        return new TeamMembership(employeeId + from, employeeId, "kitchen", from, Optional.empty());
    }

    private Operation.Output deactivate(String id, String role) {
        return new DeactivateEmployeeOperation(employees, accounts, memberships, new FakeCenterDirectory("office"),
                () -> lastMinuteOfMayInTheCanaries)
                .execute(new FakeInput("", Map.of("id", id), Map.of(), Map.of("X-Role", role)));
    }
}
