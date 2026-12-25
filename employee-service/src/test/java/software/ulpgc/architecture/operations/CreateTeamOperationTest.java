package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.model.TeamRequest;
import software.ulpgc.presence.architecture.operations.CreateTeamOperation;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamStore;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateTeamOperationTest {
    private final TeamStore teams = new InMemoryTeamStore();

    @Test
    void aManagerCreatesATeam() {
        assertThat(create(Optional.of(new TeamRequest("Cocina")), "MANAGER")).isEqualTo(Operation.Output.created("team-1"));
        assertThat(teams.findAll()).containsExactly(new Team("team-1", "Cocina"));
    }

    @Test
    void anEmployeeCannotCreateATeam() {
        assertRejected(create(Optional.of(new TeamRequest("Cocina")), "EMPLOYEE"), Operation.Output.forbidden(CreateTeamOperation.managerReason));
    }

    @Test
    void rejectsAMissingOrInvalidName() {
        assertRejected(create(Optional.empty(), "MANAGER"), Operation.Output.badRequest(CreateTeamOperation.missingReason));
        assertRejected(create(Optional.of(new TeamRequest(" ")), "MANAGER"), Operation.Output.badRequest(CreateTeamOperation.nameReason));
    }

    private void assertRejected(Operation.Output output, Operation.Output expected) {
        assertThat(output).isEqualTo(expected);
        assertThat(teams.findAll()).isEmpty();
    }

    private Operation.Output create(Optional<TeamRequest> request, String role) {
        return new CreateTeamOperation(body -> request, teams, () -> "team-1", new FakeTeamSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
