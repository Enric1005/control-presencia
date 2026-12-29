package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.model.EmployeeRequest;
import software.ulpgc.presence.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateEmployeeOperationTest {
    private static final EmployeeRequest ana = new EmployeeRequest("Ana", "office", "ana@example.com", "password-1");
    private final Iterator<String> codes = List.of("000123", "000124").iterator();
    private final EmployeeStore employees = new InMemoryEmployeeStore();
    private final FakeAccountDirectory accounts = new FakeAccountDirectory();

    @Test
    void aManagerCreatesAnActiveEmployee() {
        assertThat(create(Optional.of(ana), "MANAGER")).isEqualTo(Operation.Output.created("employee-1"));
        assertThat(employees.findAll()).containsExactly(new Employee("employee-1", "000123", "Ana", "office", "account-1", true));
        assertThat(accounts.open()).containsExactly("account-1");
    }

    @Test
    void anEmployeeCannotCreateEmployees() {
        assertRejected(create(Optional.of(ana), "EMPLOYEE"), Operation.Output.forbidden(CreateEmployeeOperation.managerReason));
    }

    @Test
    void rejectsMissingDataAndAnInvalidName() {
        assertRejected(create(Optional.empty(), "MANAGER"), Operation.Output.badRequest(CreateEmployeeOperation.missingReason));
        assertRejected(create(Optional.of(new EmployeeRequest(" ", "office", "ana@example.com", "password-1")), "MANAGER"),
                Operation.Output.badRequest(CreateEmployeeOperation.nameReason));
    }

    @Test
    void rejectsAnUnknownCenter() {
        assertRejected(create(Optional.of(new EmployeeRequest("Ana", "missing", "ana@example.com", "password-1")), "MANAGER"),
                Operation.Output.badRequest(CreateEmployeeOperation.centerReason));
    }

    @Test
    void skipsTheCodesThatAreTaken() {
        employees.add(new Employee("employee-0", "000123", "Luis", "office", "account-0", true));

        create(Optional.of(ana), "MANAGER");

        assertThat(employees.find("employee-1").orElseThrow().code()).isEqualTo("000124");
    }

    @Test
    void withoutAnAccountThereIsNoEmployee() {
        assertRejected(create(Optional.of(new EmployeeRequest("Ana", "office", FakeAccountDirectory.takenEmail, "password-1")), "MANAGER"),
                Operation.Output.badRequest(FakeAccountDirectory.takenReason));
    }

    @Test
    void theAccountIsClosedWhenSomeoneTakesTheCodeMeanwhile() {
        assertThat(createIn(new RejectingEmployeeStore())).isEqualTo(Operation.Output.conflict(CreateEmployeeOperation.codeTakenReason));
        assertThat(accounts.open()).isEmpty();
    }

    @Test
    void theAccountIsClosedWhenSavingFails() {
        assertThatThrownBy(() -> createIn(new BrokenEmployeeStore())).isInstanceOf(IllegalStateException.class);
        assertThat(accounts.open()).isEmpty();
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(employees.findAll()).isEmpty();
        assertThat(accounts.open()).isEmpty();
    }

    private Operation.Output create(Optional<EmployeeRequest> request, String role) {
        return create(request, role, employees);
    }

    private Operation.Output createIn(EmployeeStore store) {
        return create(Optional.of(ana), "MANAGER", store);
    }

    private Operation.Output create(Optional<EmployeeRequest> request, String role, EmployeeStore store) {
        return new CreateEmployeeOperation(body -> request, new FakeCenterDirectory("office"), store, accounts,
                () -> "employee-1", codes::next, new FakeEmployeeSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
