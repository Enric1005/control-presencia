package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.ports.CenterStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryCenterStore implements CenterStore {
    private final List<Center> centers = new ArrayList<>();

    @Override
    public void add(Center center) {
        centers.add(center);
    }

    @Override
    public Optional<Center> find(String id) {
        return centers.stream().filter(center -> center.id().equals(id)).findFirst();
    }

    @Override
    public List<Center> findAll() {
        return List.copyOf(centers);
    }
}
