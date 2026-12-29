package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.DetectedIncident;
import software.ulpgc.presence.architecture.model.DetectedIncidents;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.model.ReviewRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonDetectedIncidentsDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonJustificationDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonReviewDeserializer;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonIncidentDeserializersTest {
    private static final String day = """
            {"employeeId":"ana","workdayDate":"2027-05-03","incidents":[{"slotStart":"2027-05-03T08:00:00.9Z","type":"LATE_ENTRY"}]}""";

    @Test
    void readsAJustification() {
        assertThat(justification("{\"text\":\" Se averió el autobús \"}")).contains("Se averió el autobús");
        assertThat(justification("{\"text\":\"" + "a".repeat(500) + "\"}")).isPresent();
    }

    @Test
    void aJustificationNeedsAShortText() {
        assertThat(justification("{\"text\":\"" + "a".repeat(501) + "\"}")).isEmpty();
        assertThat(justification("{\"text\":\"  \"}")).isEmpty();
        assertThat(justification("{\"text\":null}")).isEmpty();
        assertThat(justification("{}")).isEmpty();
        assertThat(justification("")).isEmpty();
    }

    @Test
    void theCommentOfAReviewIsOptional() {
        assertThat(review("{\"decision\":\"ACCEPTED\",\"comment\":\"De acuerdo\"}"))
                .contains(new ReviewRequest(IncidentStatus.ACCEPTED, Optional.of("De acuerdo")));
        assertThat(review("{\"decision\":\"REJECTED\"}")).contains(new ReviewRequest(IncidentStatus.REJECTED, Optional.empty()));
        assertThat(review("{\"decision\":\"REJECTED\",\"comment\":\" \"}")).contains(new ReviewRequest(IncidentStatus.REJECTED, Optional.empty()));
    }

    @Test
    void aReviewOnlyAcceptsOrRejects() {
        assertThat(review("{\"decision\":\"CANCELLED\"}")).isEmpty();
        assertThat(review("{\"decision\":\"HOLA\"}")).isEmpty();
        assertThat(review("{\"comment\":\"De acuerdo\"}")).isEmpty();
        assertThat(review("{\"decision\":\"ACCEPTED\",\"comment\":\"" + "a".repeat(501) + "\"}")).isEmpty();
    }

    @Test
    void readsTheDetectedIncidentsOfADay() {
        assertThat(detected(day)).contains(new DetectedIncidents("ana", LocalDate.of(2027, 5, 3),
                List.of(new DetectedIncident(Instant.parse("2027-05-03T08:00:00Z"), IncidentType.LATE_ENTRY))));
    }

    @Test
    void aDayWithoutIncidentsIsValidButNotADayWithoutTheList() {
        assertThat(detected("{\"employeeId\":\"ana\",\"workdayDate\":\"2027-05-03\",\"incidents\":[]}"))
                .contains(new DetectedIncidents("ana", LocalDate.of(2027, 5, 3), List.of()));
        assertThat(detected("{\"employeeId\":\"ana\",\"workdayDate\":\"2027-05-03\"}")).isEmpty();
    }

    @Test
    void wrongDetectedDataIsRejected() {
        assertThat(detected(day.replace("LATE_ENTRY", "HOLA"))).isEmpty();
        assertThat(detected(day.replace("\"ana\"", "\" \""))).isEmpty();
        assertThat(detected(day.replace("\"workdayDate\":\"2027-05-03\"", "\"workdayDate\":\"ayer\""))).isEmpty();
    }

    private static Optional<String> justification(String body) {
        return new JsonJustificationDeserializer().deserialize(body);
    }

    private static Optional<ReviewRequest> review(String body) {
        return new JsonReviewDeserializer().deserialize(body);
    }

    private static Optional<DetectedIncidents> detected(String body) {
        return new JsonDetectedIncidentsDeserializer().deserialize(body);
    }
}
