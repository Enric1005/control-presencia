package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Center;
import java.util.List;
import java.util.Optional;

public interface CenterStore {
    void add(Center center);
    Optional<Center> find(String id);
    List<Center> findAll();
}
