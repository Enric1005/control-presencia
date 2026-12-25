package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.AccountCreation;
import software.ulpgc.presence.architecture.ports.AccountDirectory;

import java.util.ArrayList;
import java.util.List;

public class FakeAccountDirectory implements AccountDirectory {
    public static final String takenEmail = "taken@example.com";
    public static final String takenReason = "Ya hay una cuenta con ese correo electrónico";
    private final List<String> open = new ArrayList<>();

    @Override
    public AccountCreation create(String email, String password, String employeeId) {
        if (email.equals(takenEmail)) return AccountCreation.rejected(takenReason);
        open.add("account-1");
        return AccountCreation.created("account-1");
    }

    @Override
    public void close(String accountId) {
        open.remove(accountId);
    }

    public List<String> open() {
        return List.copyOf(open);
    }
}
