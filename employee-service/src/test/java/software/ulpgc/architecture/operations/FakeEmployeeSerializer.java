package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.ports.EmployeeSerializer;

import java.util.List;

public class FakeEmployeeSerializer implements EmployeeSerializer {

    @Override
    public String serialize(Employee employee) {
        return employee.id();
    }

    @Override
    public String serialize(List<Employee> employees) {
        return String.join(",", employees.stream().map(Employee::id).toList());
    }
}
