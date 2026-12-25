package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.exception.SavedException;

import java.util.List;

public interface ExceptionSerializer {
    String serialize(SavedException exception);
    String serialize(List<SavedException> exceptions);
}
