package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamSerializer;
import software.ulpgc.presence.architecture.ports.TeamStore;

public class ListTeamsOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver los equipos";
    private final TeamStore teams;
    private final TeamSerializer serializer;

    public ListTeamsOperation(TeamStore teams, TeamSerializer serializer) {
        this.teams = teams;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        return Output.ok(serializer.serialize(teams.findAll()));
    }
}
