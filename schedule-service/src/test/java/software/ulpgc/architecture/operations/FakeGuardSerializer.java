package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.guard.SavedGuard;
import software.ulpgc.presence.architecture.ports.GuardSerializer;

import java.util.List;

public class FakeGuardSerializer implements GuardSerializer {

    @Override
    public String serialize(SavedGuard guard) {
        return guard.id();
    }

    @Override
    public String serialize(List<SavedGuard> guards) {
        return String.join(",", guards.stream().map(SavedGuard::id).toList());
    }
}
