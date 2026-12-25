package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.guard.SavedGuard;

import java.util.List;

public interface GuardSerializer {
    String serialize(SavedGuard guard);
    String serialize(List<SavedGuard> guards);
}
