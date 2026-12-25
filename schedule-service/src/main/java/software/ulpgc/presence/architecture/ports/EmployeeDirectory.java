package software.ulpgc.presence.architecture.ports;


public interface EmployeeDirectory {
    boolean hasEmployee(String employeeId);
    boolean hasTeam(String teamId);
}
