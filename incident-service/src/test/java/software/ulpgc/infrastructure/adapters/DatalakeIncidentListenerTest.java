package software.ulpgc.infrastructure.adapters;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.infrastructure.adapters.DatalakeIncidentListener;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static software.ulpgc.architecture.operations.IncidentExamples.changeTo;
import static software.ulpgc.architecture.operations.IncidentExamples.openIncident;
import static software.ulpgc.architecture.operations.IncidentExamples.slotStart;

class DatalakeIncidentListenerTest {
    @TempDir
    Path datalake;

    @Test
    void writesOneLineForEachChange() throws IOException {
        DatalakeIncidentListener listener = new DatalakeIncidentListener(datalake);
        listener.onChange(openIncident());
        listener.onChange(openIncident().with(changeTo(IncidentStatus.CANCELLED)));

        assertThat(lines()).hasSize(2);
        assertThat(JsonParser.parseString(lines().getFirst())).isEqualTo(JsonParser.parseString("""
                {"type":"IncidentOpened","occurredAt":"2027-05-03T08:00:00Z","service":"incident-service","data":{
                 "incidentId":"incident-1","employeeId":"employee-1","workdayDate":"2027-05-03",
                 "slotStart":"2027-05-03T08:00:00Z","type":"LATE_ENTRY","status":"PENDING_JUSTIFICATION"}}"""));
        assertThat(lines().getLast()).contains("\"IncidentCancelled\"");
    }

    @Test
    void saysWhoDidItButNeverTheText() throws IOException {
        DatalakeIncidentListener listener = new DatalakeIncidentListener(datalake);
        Incident justified = openIncident().with(privateChangeTo(IncidentStatus.PENDING_REVIEW));
        listener.onChange(justified);
        listener.onChange(justified.with(privateChangeTo(IncidentStatus.REJECTED)));

        assertThat(lines().getFirst()).contains("\"IncidentJustified\"", "\"authorId\":\"account\"");
        assertThat(lines().getLast()).contains("\"IncidentReviewed\"", "\"status\":\"REJECTED\"");
        assertThat(lines()).noneMatch(line -> line.contains("Motivo privado"));
    }

    @Test
    void failsWhenItCannotWrite() throws IOException {
        Path file = Files.createFile(datalake.resolve("file"));

        assertThatThrownBy(() -> new DatalakeIncidentListener(file).onChange(openIncident())).isInstanceOf(UncheckedIOException.class);
    }

    private static IncidentChange privateChangeTo(IncidentStatus status) {
        return new IncidentChange(status, Optional.of("account"), Optional.of("Motivo privado"), slotStart);
    }

    private List<String> lines() throws IOException {
        return Files.readAllLines(datalake.resolve("incident-service").resolve("2027-05-03.jsonl"));
    }
}
