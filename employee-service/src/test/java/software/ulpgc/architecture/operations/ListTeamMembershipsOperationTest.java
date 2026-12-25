package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.operations.ListTeamMembershipsOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ListTeamMembershipsOperationTest {
    private static final LocalDate firstOfJune = LocalDate.of(2027, 6, 1);
    private final InMemoryTeamMembershipStore memberships = new InMemoryTeamMembershipStore();

    @Test
    void listsTheTeamsOfThoseDays() {
        addMemberships();

        assertThat(list(Map.of("from", "2027-05-31", "to", "2027-06-01"))).isEqualTo(Operation.Output.ok("ana-1,ana-2,luis-1"));
        assertThat(list(Map.of("from", "2027-05-31", "to", "2027-05-31"))).isEqualTo(Operation.Output.ok("ana-1,luis-1"));
        assertThat(list(Map.of("from", "2027-06-01", "to", "2027-06-01"))).isEqualTo(Operation.Output.ok("ana-2,luis-1"));
    }

    @Test
    void canBeAskedForOneEmployee() {
        addMemberships();

        assertThat(list(Map.of("from", "2027-06-01", "to", "2027-06-01", "employeeId", "ana"))).isEqualTo(Operation.Output.ok("ana-2"));
    }

    @Test
    void rejectsMissingWrongOrReversedDates() {
        assertThat(list(Map.of("from", "2027-06-01"))).isEqualTo(Operation.Output.badRequest(ListTeamMembershipsOperation.datesReason));
        assertThat(list(Map.of("from", "junio", "to", "2027-06-01"))).isEqualTo(Operation.Output.badRequest(ListTeamMembershipsOperation.datesReason));
        assertThat(list(Map.of("from", "2027-06-02", "to", "2027-06-01"))).isEqualTo(Operation.Output.badRequest(ListTeamMembershipsOperation.datesReason));
    }

    private void addMemberships() {
        memberships.save(new TeamMembership("ana-1", "ana", "kitchen", firstOfJune.minusYears(1), Optional.of(firstOfJune.minusDays(1))));
        memberships.save(new TeamMembership("ana-2", "ana", "bar", firstOfJune, Optional.empty()));
        memberships.save(new TeamMembership("luis-1", "luis", "bar", firstOfJune.minusYears(1), Optional.empty()));
    }

    private Operation.Output list(Map<String, String> queryParams) {
        return new ListTeamMembershipsOperation(memberships, this::idsOf).execute(new FakeInput("", Map.of(), queryParams, Map.of()));
    }

    private String idsOf(List<TeamMembership> found) {
        return String.join(",", found.stream().map(TeamMembership::id).toList());
    }
}
