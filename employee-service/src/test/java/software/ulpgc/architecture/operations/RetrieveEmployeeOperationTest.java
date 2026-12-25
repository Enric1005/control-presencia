package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.operations.RetrieveEmployeeOperation;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RetrieveEmployeeOperationTest {
    private final EmployeeStore employees = new InMemoryEmployeeStore();

    @BeforeEach
    void addEmployee() {
        employees.add(new Employee("employee-1", "000123", "Ana", "office", "account-1", true));
    }

    @Test
    void aManagerSeesAnyEmployee() {
        assertThat(retrieve("employee-1", Map.of("X-Role", "MANAGER"))).isEqualTo(Operation.Output.ok("employee-1"));
    }

    @Test
    void anEmployeeOnlySeesTheirOwnData() {
        assertThat(retrieve("employee-1", Map.of("X-Role", "EMPLOYEE", "X-Employee-Id", "employee-1")))
                .isEqualTo(Operation.Output.ok("employee-1"));
        assertThat(retrieve("employee-1", Map.of("X-Role", "EMPLOYEE", "X-Employee-Id", "employee-2")))
                .isEqualTo(Operation.Output.forbidden(RetrieveEmployeeOperation.forbiddenReason));
    }

    @Test
    void anUnknownEmployeeIsNotFound() {
        assertThat(retrieve("missing", Map.of("X-Role", "MANAGER"))).isEqualTo(Operation.Output.notFound(RetrieveEmployeeOperation.notFoundReason));
    }

    private Operation.Output retrieve(String id, Map<String, String> headers) {
        return new RetrieveEmployeeOperation(employees, new FakeEmployeeSerializer())
                .execute(new FakeInput("", Map.of("id", id), Map.of(), headers));
    }
}
