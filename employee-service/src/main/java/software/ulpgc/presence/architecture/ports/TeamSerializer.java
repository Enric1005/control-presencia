package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Team;

import java.util.List;

public interface TeamSerializer {
    String serialize(Team team);
    String serialize(List<Team> teams);
}
