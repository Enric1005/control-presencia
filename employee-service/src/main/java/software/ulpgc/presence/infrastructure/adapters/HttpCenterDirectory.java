package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.ports.CenterDirectory;

import java.net.http.HttpResponse;
import java.time.ZoneId;

public class HttpCenterDirectory implements CenterDirectory {
    private static final String validId = "[A-Za-z0-9-]{1,64}";
    private static final int ok = 200;
    private static final int notFound = 404;
    private final ServiceClient service;

    public HttpCenterDirectory(String serviceUrl) {
        this.service = new ServiceClient(serviceUrl);
    }

    @Override
    public boolean exists(String centerId) {
        if (!centerId.matches(validId)) return false;
        HttpResponse<String> answer = service.get("/centers/" + centerId);
        if (answer.statusCode() != ok && answer.statusCode() != notFound) throw service.unexpected(answer);
        return answer.statusCode() == ok;
    }

    @Override
    public ZoneId zoneOf(String centerId) {
        HttpResponse<String> answer = service.get("/centers/" + centerId);
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return ZoneId.of(JsonParser.parseString(answer.body()).getAsJsonObject().get("timeZone").getAsString());
    }
}
