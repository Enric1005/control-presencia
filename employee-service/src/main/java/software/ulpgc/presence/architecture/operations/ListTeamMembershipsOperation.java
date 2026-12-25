package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamMembershipSerializer;
import software.ulpgc.presence.architecture.ports.TeamMembershipStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ListTeamMembershipsOperation implements Operation {
    public static final String datesReason = "Escribe la primera y la última fecha, en ese orden";
    private final TeamMembershipStore memberships;
    private final TeamMembershipSerializer serializer;

    public ListTeamMembershipsOperation(TeamMembershipStore memberships, TeamMembershipSerializer serializer) {
        this.memberships = memberships;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<LocalDate> from = input.queryParam("from").flatMap(RequestedDate::in);
        Optional<LocalDate> to = input.queryParam("to").flatMap(RequestedDate::in);
        if (from.isEmpty() || to.isEmpty() || to.get().isBefore(from.get())) return Output.badRequest(datesReason);
        return Output.ok(serializer.serialize(membershipsOf(input.queryParam("employeeId"), from.get(), to.get())));
    }

    private List<TeamMembership> membershipsOf(Optional<String> employeeId, LocalDate from, LocalDate to) {
        List<TeamMembership> all = memberships.findBetween(from, to);
        if (employeeId.isEmpty()) return all;
        return all.stream().filter(membership -> membership.employeeId().equals(employeeId.get())).toList();
    }
}
