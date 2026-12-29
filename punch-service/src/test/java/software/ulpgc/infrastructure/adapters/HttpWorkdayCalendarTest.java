package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.WorkdaySlot;
import software.ulpgc.presence.infrastructure.adapters.HttpWorkdayCalendar;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpWorkdayCalendarTest {
    private static final Instant now = Instant.parse("2027-05-03T08:00:00Z");
    private static final String workdays = """
            [{"employeeId":"ana","date":"2027-05-02","slots":[]},
             {"employeeId":"ana","date":"2027-05-03","slots":[
               {"startsAt":"2027-05-03T08:00:00Z","endsAt":"2027-05-03T15:00:00Z",
                "exitAt":"2027-05-03T16:00:00Z","closeAt":"2027-05-03T17:00:00Z"}]}]""";

    @Test
    void readsTheSlotsFromYesterdayToTomorrow() throws IOException {
        try (FakeService service = FakeService.answering(200, workdays)) {
            assertThat(slotsOf("ana", service)).containsExactly(new WorkdaySlot(LocalDate.of(2027, 5, 3), now,
                    Instant.parse("2027-05-03T15:00:00Z"), Instant.parse("2027-05-03T16:00:00Z"), Instant.parse("2027-05-03T17:00:00Z")));
            assertThat(service.requests()).containsExactly("GET /workdays?employeeId=ana&from=2027-05-02&to=2027-05-04 ");
        }
    }

    @Test
    void anUnknownEmployeeHasNoSlots() throws IOException {
        try (FakeService service = FakeService.answering(404, "")) {
            assertThat(slotsOf("ana", service)).isEmpty();
            assertThat(slotsOf("ana&from=2000-01-01", service)).isEmpty();
            assertThat(service.requests()).hasSize(1);
        }
    }

    @Test
    void anyOtherAnswerOrNoneIsAFailure() throws IOException {
        FakeService service = FakeService.answering(503, "");
        assertThatThrownBy(() -> slotsOf("ana", service)).isInstanceOf(IllegalStateException.class);
        service.close();
        assertThatThrownBy(() -> slotsOf("ana", service)).isInstanceOf(IllegalStateException.class);
    }

    private static List<WorkdaySlot> slotsOf(String employeeId, FakeService service) {
        return new HttpWorkdayCalendar(service.url()).slotsAround(employeeId, now);
    }
}
