package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.ports.ExceptionSerializer;

import java.util.List;

public class FakeExceptionSerializer implements ExceptionSerializer {

    @Override
    public String serialize(SavedException exception) {
        return exception.id();
    }

    @Override
    public String serialize(List<SavedException> exceptions) {
        return String.join(",", exceptions.stream().map(SavedException::id).toList());
    }
}
