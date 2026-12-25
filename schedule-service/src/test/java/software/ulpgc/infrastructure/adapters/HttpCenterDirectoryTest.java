package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.adapters.HttpCenterDirectory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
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
    void readsTheClosingTimeIfThereIsOne() throws IOException {
        try (FakeService closes = FakeService.answering(200, "{\"closingTime\":\"00:30\"}");
             FakeService never = FakeService.answering(200, "{\"closingTime\":null}")) {
            assertThat(new HttpCenterDirectory(closes.url()).closingTimeOf("bar")).contains(LocalTime.of(0, 30));
            assertThat(new HttpCenterDirectory(never.url()).closingTimeOf("hospital")).isEmpty();
        }
    }

    @Test
    void asksForTheHolidaysOfEachYear() throws IOException {
        LocalDate newYear = LocalDate.of(2028, 1, 1);
        try (FakeService service = FakeService.answering(200, "[{\"date\":\"2028-01-01\",\"name\":\"Año Nuevo\"}]")) {
            assertThat(new HttpCenterDirectory(service.url()).holidaysOf("office", newYear.minusDays(1), newYear)).containsExactly(newYear);
            assertThat(service.requests()).containsExactly("GET /centers/office/holidays?year=2027 ", "GET /centers/office/holidays?year=2028 ");
        }
    }

    @Test
    void anyOtherAnswerIsAFailure() throws IOException {
        try (FakeService service = FakeService.answering(404, "")) {
            assertThatThrownBy(() -> new HttpCenterDirectory(service.url()).zoneOf("office")).isInstanceOf(IllegalStateException.class);
        }
    }
}
