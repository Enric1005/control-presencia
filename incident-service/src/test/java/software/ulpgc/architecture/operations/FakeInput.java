package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Map;
import java.util.Optional;

public record FakeInput(String body, Map<String, String> pathParams, Map<String, String> queryParams,
                        Map<String, String> headers) implements Operation.Input {

    public static FakeInput empty() {
        return new FakeInput("", Map.of(), Map.of(), Map.of());
    }

    @Override
    public String pathParam(String name) {
        return pathParams.get(name);
    }

    @Override
    public Optional<String> queryParam(String name) {
        return Optional.ofNullable(queryParams.get(name));
    }

    @Override
    public Optional<String> header(String name) {
        return Optional.ofNullable(headers.get(name));
    }
}
