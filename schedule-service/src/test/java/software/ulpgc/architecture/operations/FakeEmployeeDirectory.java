package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.ports.EmployeeDirectory;

public record FakeEmployeeDirectory(String knownEmployeeId, String knownTeamId) implements EmployeeDirectory {

    @Override
    public boolean hasEmployee(String employeeId) {
        return knownEmployeeId.equals(employeeId);
    }

    @Override
    public String centerOf(String employeeId) {
        return "center-of-" + employeeId;
    }

    @Override
    public boolean hasTeam(String teamId) {
        return knownTeamId.equals(teamId);
    }
}
