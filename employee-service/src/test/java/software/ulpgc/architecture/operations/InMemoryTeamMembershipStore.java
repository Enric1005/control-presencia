package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.ports.TeamMembershipStore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class InMemoryTeamMembershipStore implements TeamMembershipStore {
    private final List<TeamMembership> memberships = new ArrayList<>();

    @Override
    public Optional<TeamMembership> findLast(String employeeId) {
        return memberships.stream()
                .filter(membership -> membership.employeeId().equals(employeeId))
                .max(Comparator.comparing(TeamMembership::from));
    }

    @Override
    public List<TeamMembership> findBetween(LocalDate from, LocalDate to) {
        return memberships.stream().filter(membership -> !membership.from().isAfter(to) && membership.reaches(from)).toList();
    }

    @Override
    public void save(TeamMembership membership) {
        memberships.removeIf(other -> other.id().equals(membership.id()));
        memberships.add(membership);
    }

    @Override
    public void endAllOf(String employeeId, LocalDate lastDay) {
        memberships.removeIf(membership -> membership.employeeId().equals(employeeId) && membership.from().isAfter(lastDay));
        memberships.replaceAll(membership -> continues(membership, employeeId, lastDay) ? membership.endingOn(lastDay) : membership);
    }

    private boolean continues(TeamMembership membership, String employeeId, LocalDate lastDay) {
        return membership.employeeId().equals(employeeId) && membership.reaches(lastDay.plusDays(1));
    }

    public List<TeamMembership> all() {
        return List.copyOf(memberships);
    }
}
