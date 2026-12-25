package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.ports.CenterDirectory;

import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class HttpCenterDirectory implements CenterDirectory {
    private static final int ok = 200;
    private final ServiceClient service;

    public HttpCenterDirectory(String serviceUrl) {
        this.service = new ServiceClient(serviceUrl);
    }

    @Override
    public ZoneId zoneOf(String centerId) {
        return ZoneId.of(center(centerId).get("timeZone").getAsString());
    }

    @Override
    public Optional<LocalTime> closingTimeOf(String centerId) {
        return Optional.ofNullable(center(centerId).get("closingTime"))
                .filter(time -> !time.isJsonNull()).map(time -> LocalTime.parse(time.getAsString()));
    }

    @Override
    public Set<LocalDate> holidaysOf(String centerId, LocalDate from, LocalDate to) {
        Set<LocalDate> holidays = new HashSet<>();
        for (int year = from.getYear(); year <= to.getYear(); year++) {
            holidays.addAll(holidaysIn(answerTo("/centers/" + centerId + "/holidays?year=" + year)));
        }
        return holidays;
    }

    private Set<LocalDate> holidaysIn(JsonElement json) {
        Set<LocalDate> holidays = new HashSet<>();
        for (JsonElement holiday : json.getAsJsonArray()) {
            holidays.add(LocalDate.parse(holiday.getAsJsonObject().get("date").getAsString()));
        }
        return holidays;
    }

    private JsonObject center(String centerId) {
        return answerTo("/centers/" + centerId).getAsJsonObject();
    }

    private JsonElement answerTo(String path) {
        HttpResponse<String> answer = service.getAsManager(path);
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return JsonParser.parseString(answer.body());
    }
}
