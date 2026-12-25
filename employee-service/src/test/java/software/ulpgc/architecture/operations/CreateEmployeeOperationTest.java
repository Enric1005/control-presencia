package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.model.EmployeeRequest;
import software.ulpgc.presence.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateEmployeeOperationTest {
    private static final EmployeeRequest ana = new EmployeeRequest("000123", "Ana", "office");
    private final EmployeeStore employees = new InMemoryEmployeeStore();

    @Test
    void aManagerCreatesAnActiveEmployee() {
        assertThat(create(Optional.of(ana), "MANAGER")).isEqualTo(Operation.Output.created("employee-1"));
        assertThat(employees.findAll()).containsExactly(new Employee("employee-1", "000123", "Ana", "office", true));
    }

    @Test
    void anEmployeeCannotCreateEmployees() {
        assertRejected(create(Optional.of(ana), "EMPLOYEE"), Operation.Output.forbidden(CreateEmployeeOperation.managerReason));
    }

    @Test
    void rejectsMissingDataAndAnInvalidCodeOrName() {
        assertRejected(create(Optional.empty(), "MANAGER"), Operation.Output.badRequest(CreateEmployeeOperation.missingReason));
        assertRejected(create(Optional.of(new EmployeeRequest("123", "Ana", "office")), "MANAGER"),
                Operation.Output.badRequest(CreateEmployeeOperation.codeReason));
        assertRejected(create(Optional.of(new EmployeeRequest("000123", " ", "office")), "MANAGER"),
                Operation.Output.badRequest(CreateEmployeeOperation.nameReason));
    }

    @Test
    void rejectsAnUnknownCenter() {
        assertRejected(create(Optional.of(new EmployeeRequest("000123", "Ana", "missing")), "MANAGER"),
                Operation.Output.badRequest(CreateEmployeeOperation.centerReason));
    }

    @Test
    void theCodeCannotBeRepeated() {
        employees.add(new Employee("employee-0", "000123", "Luis", "office", true));

        assertThat(create(Optional.of(ana), "MANAGER")).isEqualTo(Operation.Output.conflict(CreateEmployeeOperation.codeTakenReason));
        assertThat(employees.findAll()).hasSize(1);
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(employees.findAll()).isEmpty();
    }

    private Operation.Output create(Optional<EmployeeRequest> request, String role) {
        return new CreateEmployeeOperation(body -> request, new FakeCenterDirectory("office"), employees, () -> "employee-1", new FakeEmployeeSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
