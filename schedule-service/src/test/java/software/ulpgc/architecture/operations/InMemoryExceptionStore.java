package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.ports.ExceptionStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryExceptionStore implements ExceptionStore {
    private final List<SavedException> exceptions = new ArrayList<>();

    @Override
    public void add(SavedException exception) {
        exceptions.add(exception);
    }

    @Override
    public void remove(String id) {
        exceptions.removeIf(saved -> saved.id().equals(id));
    }

    @Override
    public Optional<SavedException> find(String id) {
        return exceptions.stream().filter(saved -> saved.id().equals(id)).findFirst();
    }

    @Override
    public List<SavedException> findAll() {
        return List.copyOf(exceptions);
    }

    @Override
    public List<SavedException> findOf(String employeeId) {
        return exceptions.stream().filter(saved -> saved.exception().employeeId().equals(employeeId)).toList();
    }
}
