package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.architecture.ports.Operation;

public class CloseAccountOperation implements Operation {
    private final AccountStore accounts;

    public CloseAccountOperation(AccountStore accounts) {
        this.accounts = accounts;
    }

    @Override
    public Output execute(Input input) {
        accounts.close(input.pathParam("id"));
        return Output.noContent();
    }
}
