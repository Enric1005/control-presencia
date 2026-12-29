package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.ports.PunchListener;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class DatalakePunchListener implements PunchListener {
    private static final String service = "punch-service";
    private final Path folder;

    public DatalakePunchListener(Path datalake) {
        this.folder = datalake.resolve(service);
    }

    @Override
    public synchronized void onPunch(Punch punch) {
        try {
            Files.createDirectories(folder);
            Files.writeString(fileOf(punch), eventOf(punch) + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private Path fileOf(Punch punch) {
        return folder.resolve(LocalDate.ofInstant(punch.recordedAt(), ZoneOffset.UTC) + ".jsonl");
    }

    private JsonObject eventOf(Punch punch) {
        JsonObject event = new JsonObject();
        event.addProperty("type", punch.replacesId().isPresent() ? "PunchCorrected" : "PunchRecorded");
        event.addProperty("occurredAt", punch.recordedAt().toString());
        event.addProperty("service", service);
        event.add("data", dataOf(punch));
        return event;
    }

    private JsonObject dataOf(Punch punch) {
        JsonObject data = new JsonObject();
        data.addProperty("punchId", punch.id());
        data.addProperty("employeeId", punch.employeeId());
        data.addProperty("workdayDate", punch.workdayDate().toString());
        data.addProperty("slotStart", punch.slotStart().toString());
        data.addProperty("type", punch.type().name());
        data.addProperty("at", punch.at().toString());
        data.addProperty("origin", punch.origin().name());
        punch.authorId().ifPresent(authorId -> data.addProperty("authorId", authorId));
        punch.replacesId().ifPresent(replacesId -> data.addProperty("replacesId", replacesId));
        return data;
    }
}
