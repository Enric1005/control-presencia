package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.DetectedIncident;
import software.ulpgc.presence.architecture.model.DetectedIncidents;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.DetectedIncidentsDeserializer;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JsonDetectedIncidentsDeserializer implements DetectedIncidentsDeserializer {

    @Override
    public Optional<DetectedIncidents> deserialize(String body) {
        try {
            return Optional.of(dayIn(JsonParser.parseString(body).getAsJsonObject()))
                    .filter(day -> !day.employeeId().isBlank());
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private DetectedIncidents dayIn(JsonObject json) {
        return new DetectedIncidents(
                json.get("employeeId").getAsString(),
                RequestedDate.in(json.get("workdayDate").getAsString()).orElseThrow(),
                incidentsIn(json.getAsJsonArray("incidents")));
    }

    private List<DetectedIncident> incidentsIn(JsonArray json) {
        List<DetectedIncident> incidents = new ArrayList<>();
        for (JsonElement incident : json) {
            incidents.add(incidentIn(incident.getAsJsonObject()));
        }
        return incidents;
    }

    private DetectedIncident incidentIn(JsonObject json) {
        return new DetectedIncident(
                Instant.parse(json.get("slotStart").getAsString()).truncatedTo(ChronoUnit.SECONDS),
                IncidentType.valueOf(json.get("type").getAsString()));
    }
}
