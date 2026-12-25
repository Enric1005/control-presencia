package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.guard.SavedGuard;

import java.util.List;
import java.util.Optional;

public interface GuardStore {
    void add(SavedGuard guard);
    void remove(String id);
    Optional<SavedGuard> find(String id);
    List<SavedGuard> findAll();
    List<SavedGuard> findOf(String employeeId);
}
