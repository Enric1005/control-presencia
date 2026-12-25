package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;
import software.ulpgc.presence.architecture.operations.ListExceptionsOperation;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ListExceptionsOperationTest {
    private static final LocalDate first = LocalDate.of(2027, 8, 1);
    private final ExceptionStore exceptions = new InMemoryExceptionStore();

    @BeforeEach
    void addExceptions() {
        exceptions.add(new SavedException("ana-1", exceptionOf("ana")));
        exceptions.add(new SavedException("luis-1", exceptionOf("luis")));
    }

    @Test
    void aManagerSeesAllOrThoseOfAnEmployee() {
        assertThat(list(Map.of(), "MANAGER")).isEqualTo(Operation.Output.ok("ana-1,luis-1"));
        assertThat(list(Map.of("employeeId", "ana"), "MANAGER")).isEqualTo(Operation.Output.ok("ana-1"));
    }

    @Test
    void anEmployeeCannotSeeThem() {
        assertThat(list(Map.of(), "EMPLOYEE")).isEqualTo(Operation.Output.forbidden(ListExceptionsOperation.managerReason));
    }

    private static ScheduleException exceptionOf(String employeeId) {
        return new ScheduleException(employeeId, first, first, "Viaje", List.of());
    }

    private Operation.Output list(Map<String, String> queryParams, String role) {
        return new ListExceptionsOperation(exceptions, new FakeExceptionSerializer())
                .execute(new FakeInput("", Map.of(), queryParams, Map.of("X-Role", role)));
    }
}
