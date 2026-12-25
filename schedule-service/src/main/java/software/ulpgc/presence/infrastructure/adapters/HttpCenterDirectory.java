package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.ports.CenterDirectory;

import java.net.http.HttpResponse;
import java.time.ZoneId;

public class HttpCenterDirectory implements CenterDirectory {
    private static final int ok = 200;
    private final ServiceClient service;

    public HttpCenterDirectory(String serviceUrl) {
        this.service = new ServiceClient(serviceUrl);
    }

    @Override
    public ZoneId zoneOf(String centerId) {
        HttpResponse<String> answer = service.getAsManager("/centers/" + centerId);
        if (answer.statusCode() != ok) throw service.unexpected(answer);
        return ZoneId.of(JsonParser.parseString(answer.body()).getAsJsonObject().get("timeZone").getAsString());
    }
}
