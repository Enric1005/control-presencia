package software.ulpgc.presence.architecture.model;

import java.util.Optional;

public record AccountCreation(Optional<String> accountId, String rejection) {

    public static AccountCreation created(String accountId) {
        return new AccountCreation(Optional.of(accountId), "");
    }

    public static AccountCreation rejected(String reason) {
        return new AccountCreation(Optional.empty(), reason);
    }
}
