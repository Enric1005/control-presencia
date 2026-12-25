package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Employee;

import java.util.List;

public interface EmployeeSerializer {
    String serialize(Employee employee);
    String serialize(List<Employee> employees);
}
