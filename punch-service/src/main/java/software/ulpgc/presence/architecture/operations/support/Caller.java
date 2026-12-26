package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public record Caller(Optional<String> employeeId) {

    public static Caller of(Operation.Input input){
        return new Caller(input.header("X-Employee-Id"));
    }
}
