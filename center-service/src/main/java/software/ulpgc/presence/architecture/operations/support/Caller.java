package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public record Caller(Optional<String> role) {

    public static Caller of(Operation.Input input) {
        return new Caller(input.header("X-Role"));
    }

    public boolean isManager() {
        return role.isPresent() && role.get().equals("MANAGER");
    }
}
