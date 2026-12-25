package software.ulpgc.presence.architecture.ports;


public interface EmployeeDirectory {
    boolean hasEmployee(String employeeId);
    String centerOf(String employeeId);
    boolean hasTeam(String teamId);
}
