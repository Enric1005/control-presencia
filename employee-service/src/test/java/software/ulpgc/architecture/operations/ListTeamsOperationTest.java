package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.operations.ListTeamsOperation;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamStore;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ListTeamsOperationTest {
    private final TeamStore teams = new InMemoryTeamStore();

    @Test
    void aManagerSeesAll() {
        teams.add(new Team("team-1", "Cocina"));
        teams.add(new Team("team-2", "Cocina"));

        assertThat(listAs("MANAGER")).isEqualTo(Operation.Output.ok("team-1,team-2"));
    }

    @Test
    void anEmployeeCannotSeeThem() {
        assertThat(listAs("EMPLOYEE")).isEqualTo(Operation.Output.forbidden(ListTeamsOperation.managerReason));
    }

    private Operation.Output listAs(String role) {
        return new ListTeamsOperation(teams, new FakeTeamSerializer())
                .execute(new FakeInput("", Map.of(), Map.of(), Map.of("X-Role", role)));
    }
}
