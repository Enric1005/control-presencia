package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.AccountCreation;
import software.ulpgc.presence.architecture.ports.AccountDirectory;
import software.ulpgc.presence.infrastructure.adapters.HttpAccountDirectory;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpAccountDirectoryTest {

    @Test
    void createsAnAccount() throws IOException {
        try (FakeService service = FakeService.answering(201, "{\"id\":\"account-1\"}")) {
            assertThat(createIn(service)).isEqualTo(AccountCreation.created("account-1"));
            assertThat(service.requests()).containsExactly(
                    "POST /accounts {\"email\":\"ana@example.com\",\"password\":\"password-1\",\"employeeId\":\"ana\"}");
        }
    }

    @Test
    void keepsTheReasonOfARejection() throws IOException {
        try (FakeService invalid = FakeService.answering(400, "El correo no es válido");
             FakeService taken = FakeService.answering(409, "Ese correo ya existe")) {
            assertThat(createIn(invalid)).isEqualTo(AccountCreation.rejected("El correo no es válido"));
            assertThat(createIn(taken)).isEqualTo(AccountCreation.rejected("Ese correo ya existe"));
        }
    }

    @Test
    void closesAnAccount() throws IOException {
        try (FakeService service = FakeService.answering(204, "")) {
            directoryOf(service).close("account-1");

            assertThat(service.requests()).containsExactly("POST /accounts/account-1/closing ");
        }
    }

    @Test
    void anyOtherAnswerIsAFailure() throws IOException {
        try (FakeService service = FakeService.answering(503, "")) {
            assertThatThrownBy(() -> createIn(service)).isInstanceOf(IllegalStateException.class);
            assertThatThrownBy(() -> directoryOf(service).close("account-1")).isInstanceOf(IllegalStateException.class);
        }
    }

    @Test
    void aStoppedServiceIsAFailure() throws IOException {
        FakeService service = FakeService.answering(201, "{}");
        service.close();

        assertThatThrownBy(() -> createIn(service)).isInstanceOf(IllegalStateException.class);
    }

    private static AccountCreation createIn(FakeService service) {
        return directoryOf(service).create("ana@example.com", "password-1", "ana");
    }

    private static AccountDirectory directoryOf(FakeService service) {
        return new HttpAccountDirectory(service.url());
    }
}
