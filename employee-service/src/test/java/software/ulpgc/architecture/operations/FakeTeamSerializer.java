package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.ports.TeamSerializer;

import java.util.List;

public class FakeTeamSerializer implements TeamSerializer {

    @Override
    public String serialize(Team team) {
        return team.id();
    }

    @Override
    public String serialize(List<Team> teams) {
        return String.join(",", teams.stream().map(Team::id).toList());
    }
}
