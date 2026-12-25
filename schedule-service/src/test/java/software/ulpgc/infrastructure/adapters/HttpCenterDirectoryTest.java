package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.adapters.HttpCenterDirectory;

import java.io.IOException;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpCenterDirectoryTest {

    @Test
    void readsTheZoneOfACenter() throws IOException {
        try (FakeService service = FakeService.answering(200, "{\"timeZone\":\"Atlantic/Canary\"}")) {
            assertThat(new HttpCenterDirectory(service.url()).zoneOf("office")).isEqualTo(ZoneId.of("Atlantic/Canary"));
            assertThat(service.requests()).containsExactly("GET /centers/office ");
        }
    }

    @Test
    void anyOtherAnswerIsAFailure() throws IOException {
        try (FakeService service = FakeService.answering(404, "")) {
            assertThatThrownBy(() -> new HttpCenterDirectory(service.url()).zoneOf("office")).isInstanceOf(IllegalStateException.class);
        }
    }
}
