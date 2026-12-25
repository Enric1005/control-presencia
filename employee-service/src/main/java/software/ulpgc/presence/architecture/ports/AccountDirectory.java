package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.AccountCreation;

public interface AccountDirectory {
    AccountCreation create(String email, String password, String employeeId);
    void close(String accountId);
}
