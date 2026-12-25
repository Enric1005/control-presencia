package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.ports.GuardStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryGuardStore implements GuardStore {
    private final List<SavedGuard> guards = new ArrayList<>();

    @Override
    public void add(SavedGuard guard) {
        guards.add(guard);
    }

    @Override
    public void remove(String id) {
        guards.removeIf(saved -> saved.id().equals(id));
    }

    @Override
    public Optional<SavedGuard> find(String id) {
        return guards.stream().filter(saved -> saved.id().equals(id)).findFirst();
    }

    @Override
    public List<SavedGuard> findAll() {
        return List.copyOf(guards);
    }

    @Override
    public List<SavedGuard> findOf(String employeeId) {
        return guards.stream().filter(saved -> saved.guard().employeeId().equals(employeeId)).toList();
    }
}
