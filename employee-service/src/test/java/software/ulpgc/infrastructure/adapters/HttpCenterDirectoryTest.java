package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.infrastructure.adapters.HttpCenterDirectory;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpCenterDirectoryTest {

    @Test
    void aFoundCenterExists() throws IOException {
        try (FakeService service = FakeService.answering(200, "{}")) {
            assertThat(directoryOf(service).exists("office-1")).isTrue();
            assertThat(service.requests()).containsExactly("GET /centers/office-1 ");
        }
    }

    @Test
    void aMissingCenterDoesNotExist() throws IOException {
        try (FakeService service = FakeService.answering(404, "")) {
            assertThat(directoryOf(service).exists("office-1")).isFalse();
        }
    }

    @Test
    void anIdThatCannotBeACenterIsNotEvenAsked() throws IOException {
        try (FakeService service = FakeService.answering(200, "{}")) {
            assertThat(directoryOf(service).exists("../health")).isFalse();
            assertThat(directoryOf(service).exists("")).isFalse();
            assertThat(service.requests()).isEmpty();
        }
    }

    @Test
    void anyOtherAnswerIsAFailure() throws IOException {
        try (FakeService service = FakeService.answering(503, "")) {
            assertThatThrownBy(() -> directoryOf(service).exists("office-1")).isInstanceOf(IllegalStateException.class);
        }
    }

    @Test
    void aStoppedServiceIsAFailure() throws IOException {
        FakeService service = FakeService.answering(200, "{}");
        service.close();

        assertThatThrownBy(() -> directoryOf(service).exists("office-1")).isInstanceOf(IllegalStateException.class);
    }

    private static CenterDirectory directoryOf(FakeService service) {
        return new HttpCenterDirectory(service.url());
    }
}
