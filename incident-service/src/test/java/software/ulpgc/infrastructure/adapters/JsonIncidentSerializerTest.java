package software.ulpgc.infrastructure.adapters;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.infrastructure.adapters.JsonIncidentSerializer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.IncidentExamples.now;
import static software.ulpgc.architecture.operations.IncidentExamples.openIncident;

class JsonIncidentSerializerTest {
    private static final String open = """
            {"id":"incident-1","employeeId":"employee-1","workdayDate":"2027-05-03","slotStart":"2027-05-03T08:00:00Z",
             "type":"LATE_ENTRY","status":"PENDING_JUSTIFICATION",
             "changes":[{"status":"PENDING_JUSTIFICATION","at":"2027-05-03T08:00:00Z"}]}""";
    private static final String justified = """
            {"id":"incident-1","employeeId":"employee-1","workdayDate":"2027-05-03","slotStart":"2027-05-03T08:00:00Z",
             "type":"LATE_ENTRY","status":"PENDING_REVIEW",
             "changes":[{"status":"PENDING_JUSTIFICATION","at":"2027-05-03T08:00:00Z"},
              {"status":"PENDING_REVIEW","at":"2027-05-03T10:00:00Z","authorId":"account-1","text":"Se averió el autobús"}]}""";
    private final JsonIncidentSerializer serializer = new JsonIncidentSerializer();

    @Test
    void writesTheIncidentWithItsHistory() {
        assertThat(JsonParser.parseString(serializer.serialize(withReason()))).isEqualTo(JsonParser.parseString(justified));
    }

    @Test
    void writesAList() {
        assertThat(JsonParser.parseString(serializer.serialize(List.of(openIncident(), withReason()))))
                .isEqualTo(JsonParser.parseString("[" + open + "," + justified + "]"));
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }

    private static Incident withReason() {
        return openIncident().with(new IncidentChange(
                IncidentStatus.PENDING_REVIEW, Optional.of("account-1"), Optional.of("Se averió el autobús"), now));
    }
}
