package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.ports.EmployeeStore;

import java.util.List;
import java.util.Optional;

public class BrokenEmployeeStore implements EmployeeStore {

    @Override
    public boolean add(Employee employee) {
        throw new IllegalStateException("The database is down");
    }

    @Override
    public boolean hasCode(String code) {
        return false;
    }

    @Override
    public void deactivate(String id) {
    }

    @Override
    public Optional<Employee> find(String id) {
        return Optional.empty();
    }

    @Override
    public List<Employee> findAll() {
        return List.of();
    }
}
