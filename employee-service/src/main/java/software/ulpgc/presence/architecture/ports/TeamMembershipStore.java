package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.TeamMembership;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TeamMembershipStore {
    Optional<TeamMembership> findLast(String employeeId);
    List<TeamMembership> findBetween(LocalDate from, LocalDate to);
    void save(TeamMembership membership);
    void endAllOf(String employeeId, LocalDate lastDay);
}
