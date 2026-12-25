package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.operations.DeactivateEmployeeOperation;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DeactivateEmployeeOperationTest {
    private final EmployeeStore employees = new InMemoryEmployeeStore();
    private final FakeAccountDirectory accounts = new FakeAccountDirectory();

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

    private Operation.Output deactivate(String id, String role) {
        return new DeactivateEmployeeOperation(employees, accounts)
                .execute(new FakeInput("", Map.of("id", id), Map.of(), Map.of("X-Role", role)));
    }
}
