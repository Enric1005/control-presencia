package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.exception.SavedException;

import java.util.List;
import java.util.Optional;

public interface ExceptionStore {
    void add(SavedException exception);
    void remove(String id);
    Optional<SavedException> find(String id);
    List<SavedException> findAll();
    List<SavedException> findOf(String employeeId);
}
