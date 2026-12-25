package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.ports.TeamStore;

import java.util.ArrayList;
import java.util.List;

public class InMemoryTeamStore implements TeamStore {
    private final List<Team> teams = new ArrayList<>();

    @Override
    public void add(Team team) {
        teams.add(team);
    }

    @Override
    public List<Team> findAll() {
        return List.copyOf(teams);
    }
}
