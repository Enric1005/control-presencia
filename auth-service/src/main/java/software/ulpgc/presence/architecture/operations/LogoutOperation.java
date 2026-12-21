package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.SessionStore;

public class LogoutOperation implements Operation {
    private final SessionStore sessions;

    public LogoutOperation(SessionStore sessions) {
        this.sessions = sessions;
    }

    @Override
    public Output execute(Input input) {
        sessions.remove(input.pathParam("token"));
        return Output.noContent();
    }
}
