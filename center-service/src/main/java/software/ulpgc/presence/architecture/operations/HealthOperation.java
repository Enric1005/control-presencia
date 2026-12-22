package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.ports.Operation;

public class HealthOperation implements Operation {
    public static final String healthy = "{\"status\":\"UP\"}";

    @Override
    public Output execute(Input input) {
        return Output.ok(healthy);
    }
}
