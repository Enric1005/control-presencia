package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Team;

import java.util.List;

public interface TeamStore {
    void add(Team team);
    List<Team> findAll();
}
