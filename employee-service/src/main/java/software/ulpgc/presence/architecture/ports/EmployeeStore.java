package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeStore {
    boolean add(Employee employee);
    Optional<Employee> find(String id);
    List<Employee> findAll();
}
