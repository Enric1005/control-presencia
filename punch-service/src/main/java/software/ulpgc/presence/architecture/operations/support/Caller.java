package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public record Caller(Optional<String> role, Optional<String> accountId, Optional<String> employeeId) {

    public static Caller of(Operation.Input input) {
        return new Caller(input.header("X-Role"), input.header("X-Account-Id"), input.header("X-Employee-Id"));
    }

    public boolean isManager() {
        return role.filter("MANAGER"::equals).isPresent();
    }

    public boolean canSee(String employee) {
        return isManager() || is(employee);
    }

    public boolean is(String employee) {
        return employeeId.filter(employee::equals).isPresent();
    }
}
