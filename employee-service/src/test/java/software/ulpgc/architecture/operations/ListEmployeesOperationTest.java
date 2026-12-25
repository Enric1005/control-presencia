package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.operations.ListEmployeesOperation;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ListEmployeesOperationTest {
    private final EmployeeStore employees = new InMemoryEmployeeStore();

    @Test
    void aManagerSeesAll() {
        employees.add(new Employee("employee-1", "employee-1", "Ana", "center-1", "account-1", true));
        employees.add(new Employee("employee-2", "employee-2", "Ana", "center-1", "account-1", true));

        assertThat(listAs("MANAGER")).isEqualTo(Operation.Output.ok("employee-1,employee-2"));
    }

    @Test
    void anEmployeeCannotSeeThem() {
        assertThat(listAs("EMPLOYEE")).isEqualTo(Operation.Output.forbidden(ListEmployeesOperation.managerReason));
    }

    private Operation.Output listAs(String role) {
        return new ListEmployeesOperation(employees, new FakeEmployeeSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
