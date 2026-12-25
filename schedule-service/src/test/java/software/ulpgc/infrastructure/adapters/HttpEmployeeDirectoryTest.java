package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.infrastructure.adapters.HttpEmployeeDirectory;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpEmployeeDirectoryTest {

    @Test
    void findsAnEmployee() throws IOException {
        try (FakeService found = FakeService.answering(200, "{}"); FakeService missing = FakeService.answering(404, "")) {
            assertThat(directoryOf(found).hasEmployee("ana")).isTrue();
            assertThat(found.requests()).containsExactly("GET /employees/ana ");
            assertThat(directoryOf(missing).hasEmployee("ana")).isFalse();
        }
    }

    @Test
    void anIdThatCannotBeAnEmployeeIsNotEvenAsked() throws IOException {
        try (FakeService service = FakeService.answering(200, "{}")) {
            assertThat(directoryOf(service).hasEmployee("../health")).isFalse();
            assertThat(service.requests()).isEmpty();
        }
    }

    @Test
    void readsTheCenterOfAnEmployee() throws IOException {
        try (FakeService service = FakeService.answering(200, "{\"centerId\":\"office\"}")) {
            assertThat(directoryOf(service).centerOf("ana")).isEqualTo("office");
        }
    }

    @Test
    void findsATeamAmongAll() throws IOException {
        try (FakeService service = FakeService.answering(200, "[{\"id\":\"kitchen\"},{\"id\":\"bar\"}]")) {
            assertThat(directoryOf(service).hasTeam("bar")).isTrue();
            assertThat(directoryOf(service).hasTeam("office")).isFalse();
        }
    }

    @Test
    void anyOtherAnswerOrNoneIsAFailure() throws IOException {
        FakeService service = FakeService.answering(503, "");
        assertFails(service);
        service.close();
        assertFails(service);
    }

    private static void assertFails(FakeService service) {
        assertThatThrownBy(() -> directoryOf(service).hasEmployee("ana")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> directoryOf(service).hasTeam("bar")).isInstanceOf(IllegalStateException.class);
    }

    private static EmployeeDirectory directoryOf(FakeService service) {
        return new HttpEmployeeDirectory(service.url());
    }
}
