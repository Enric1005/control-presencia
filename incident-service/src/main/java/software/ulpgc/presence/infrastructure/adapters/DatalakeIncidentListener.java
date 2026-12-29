package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.ports.IncidentListener;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class DatalakeIncidentListener implements IncidentListener {
    private static final String service = "incident-service";
    private final Path folder;

    public DatalakeIncidentListener(Path datalake) {
        this.folder = datalake.resolve(service);
    }

    @Override
    public synchronized void onChange(Incident incident) {
        IncidentChange change = incident.changes().getLast();
        try {
            Files.createDirectories(folder);
            Files.writeString(fileOf(change), eventOf(incident, change) + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private Path fileOf(IncidentChange change) {
        return folder.resolve(LocalDate.ofInstant(change.at(), ZoneOffset.UTC) + ".jsonl");
    }

    private JsonObject eventOf(Incident incident, IncidentChange change) {
        JsonObject event = new JsonObject();
        event.addProperty("type", typeOf(change.status()));
        event.addProperty("occurredAt", change.at().toString());
        event.addProperty("service", service);
        event.add("data", dataOf(incident, change));
        return event;
    }

    private String typeOf(IncidentStatus status) {
        return switch (status) {
            case PENDING_JUSTIFICATION -> "IncidentOpened";
            case PENDING_REVIEW -> "IncidentJustified";
            case ACCEPTED, REJECTED -> "IncidentReviewed";
            case CANCELLED -> "IncidentCancelled";
        };
    }

    private JsonObject dataOf(Incident incident, IncidentChange change) {
        JsonObject data = new JsonObject();
        data.addProperty("incidentId", incident.id());
        data.addProperty("employeeId", incident.employeeId());
        data.addProperty("workdayDate", incident.workdayDate().toString());
        data.addProperty("slotStart", incident.slotStart().toString());
        data.addProperty("type", incident.type().name());
        data.addProperty("status", change.status().name());
        change.authorId().ifPresent(authorId -> data.addProperty("authorId", authorId));
        return data;
    }
}
