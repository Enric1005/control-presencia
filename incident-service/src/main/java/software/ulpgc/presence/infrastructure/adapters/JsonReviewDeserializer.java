package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.ReviewRequest;
import software.ulpgc.presence.architecture.ports.ReviewDeserializer;

import java.util.Optional;
import java.util.Set;

public class JsonReviewDeserializer implements ReviewDeserializer {
    private static final Set<IncidentStatus> decisions = Set.of(IncidentStatus.ACCEPTED, IncidentStatus.REJECTED);

    @Override
    public Optional<ReviewRequest> deserialize(String body) {
        try {
            return Optional.of(requestIn(JsonParser.parseString(body).getAsJsonObject()))
                    .filter(request -> decisions.contains(request.decision()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private ReviewRequest requestIn(JsonObject json) {
        return new ReviewRequest(IncidentStatus.valueOf(json.get("decision").getAsString()), JsonIncidentText.in(json, "comment"));
    }
}
