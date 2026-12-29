package software.ulpgc.infrastructure.adapters;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.infrastructure.adapters.DatalakePunchListener;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatalakePunchListenerTest {
    private static final Instant lastSecond = Instant.parse("2027-05-03T23:59:59Z");
    private static final Punch entry = new Punch("a", "ana", LocalDate.of(2027, 5, 3), Instant.parse("2027-05-03T23:00:00Z"),
            PunchType.IN, lastSecond, lastSecond, PunchOrigin.WEB, Optional.empty(), Optional.empty(), Optional.empty());
    private static final Punch correction = new Punch("b", "ana", LocalDate.of(2027, 5, 3), Instant.parse("2027-05-03T23:00:00Z"),
            PunchType.IN, lastSecond, lastSecond.plusSeconds(1), PunchOrigin.MANUAL, Optional.of("account"),
            Optional.of("Motivo privado"), Optional.of("a"));

    @TempDir
    Path datalake;

    @Test
    void writesOneLineForEachPunchInTheFileOfItsDay() throws IOException {
        DatalakePunchListener listener = new DatalakePunchListener(datalake);
        listener.onPunch(entry);
        listener.onPunch(entry);
        listener.onPunch(correction);

        assertThat(linesOf("2027-05-03")).hasSize(2);
        assertThat(linesOf("2027-05-04")).hasSize(1);
        assertThat(JsonParser.parseString(linesOf("2027-05-03").getFirst())).isEqualTo(JsonParser.parseString("""
                {"type":"PunchRecorded","occurredAt":"2027-05-03T23:59:59Z","service":"punch-service","data":{
                 "punchId":"a","employeeId":"ana","workdayDate":"2027-05-03","slotStart":"2027-05-03T23:00:00Z",
                 "type":"IN","at":"2027-05-03T23:59:59Z","origin":"WEB"}}"""));
    }

    @Test
    void aCorrectionSaysWhatItReplacesButNotTheReason() throws IOException {
        new DatalakePunchListener(datalake).onPunch(correction);

        assertThat(linesOf("2027-05-04").getFirst())
                .contains("\"PunchCorrected\"", "\"replacesId\":\"a\"", "\"authorId\":\"account\"")
                .doesNotContain("Motivo privado");
    }

    @Test
    void failsWhenItCannotWrite() throws IOException {
        Path file = Files.createFile(datalake.resolve("file"));
        assertThatThrownBy(() -> new DatalakePunchListener(file).onPunch(entry)).isInstanceOf(UncheckedIOException.class);
    }

    private List<String> linesOf(String day) throws IOException {
        return Files.readAllLines(datalake.resolve("punch-service").resolve(day + ".jsonl"));
    }
}
