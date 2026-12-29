package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.WorkdaySlot;
import software.ulpgc.presence.architecture.ports.WorkdayCalendar;

import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class HttpWorkdayCalendar implements WorkdayCalendar {
    private static final String validId = "[A-Za-z0-9-]{1,64}";
    private static final int ok = 200;
    private static final int notFound = 404;
    private final ServiceClient service;

    public HttpWorkdayCalendar(String serviceUrl) {
        this.service = new ServiceClient(serviceUrl);
    }

    @Override
    public List<WorkdaySlot> slotsAround(String employeeId, Instant now) {
        if (!employeeId.matches(validId)) return List.of();
        LocalDate today = LocalDate.ofInstant(now, ZoneOffset.UTC);
        HttpResponse<String> answer = service.getAsManager("/workdays?employeeId=" + employeeId
                + "&from=" + today.minusDays(1) + "&to=" + today.plusDays(1));
        if (answer.statusCode() == notFound) return List.of();
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return slotsIn(answer.body());
    }

    private List<WorkdaySlot> slotsIn(String body) {
        List<WorkdaySlot> slots = new ArrayList<>();
        for (JsonElement workday : JsonParser.parseString(body).getAsJsonArray()) {
            slots.addAll(slotsOf(workday.getAsJsonObject()));
        }
        return slots;
    }

    private List<WorkdaySlot> slotsOf(JsonObject workday) {
        LocalDate date = LocalDate.parse(workday.get("date").getAsString());
        return workday.getAsJsonArray("slots").asList().stream().map(slot -> slotIn(slot.getAsJsonObject(), date)).toList();
    }

    private WorkdaySlot slotIn(JsonObject json, LocalDate date) {
        return new WorkdaySlot(date, instantIn(json, "startsAt"), instantIn(json, "endsAt"),
                instantIn(json, "exitAt"), instantIn(json, "closeAt"));
    }

    private Instant instantIn(JsonObject json, String field) {
        return Instant.parse(json.get(field).getAsString());
    }
}
