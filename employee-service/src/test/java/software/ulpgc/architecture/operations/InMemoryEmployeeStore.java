package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.ports.EmployeeStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryEmployeeStore implements EmployeeStore {
    private final List<Employee> employees = new ArrayList<>();

    @Override
    public boolean add(Employee employee) {
        if (employees.stream().anyMatch(other -> other.code().equals(employee.code()))) return false;
        return employees.add(employee);
    }

    @Override
    public Optional<Employee> find(String id) {
        return employees.stream().filter(employee -> employee.id().equals(id)).findFirst();
    }

    @Override
    public List<Employee> findAll() {
        return List.copyOf(employees);
    }
}
