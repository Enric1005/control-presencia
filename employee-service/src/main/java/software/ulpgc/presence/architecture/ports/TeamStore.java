package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Team;

import java.util.List;
import java.util.Optional;

public interface TeamStore {
    void add(Team team);
    List<Team> findAll();
    Optional<Team> find(String id);
}
