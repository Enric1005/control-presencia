package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.ports.CenterDirectory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.ZoneId;

public class HttpCenterDirectory implements CenterDirectory {
    private static final Duration timeout = Duration.ofSeconds(5);
    private static final String validId = "[A-Za-z0-9-]{1,64}";
    private static final int ok = 200;
    private static final int notFound = 404;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build();
    private final String centersUrl;

    public HttpCenterDirectory(String serviceUrl) {
        this.centersUrl = serviceUrl + "/centers/";
    }

    @Override
    public boolean exists(String centerId) {
        if (!centerId.matches(validId)) return false;
        int status = centerAnswer(centerId).statusCode();
        if (status != ok && status != notFound) throw new IllegalStateException("center-service answered " + status);
        return status == ok;
    }

    @Override
    public ZoneId zoneOf(String centerId) {
        HttpResponse<String> answer = centerAnswer(centerId);
        if (answer.statusCode() != ok) throw new IllegalStateException("center-service answered " + answer.statusCode());
        return ZoneId.of(JsonParser.parseString(answer.body()).getAsJsonObject().get("timeZone").getAsString());
    }

    private HttpResponse<String> centerAnswer(String centerId) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(centersUrl + centerId)).timeout(timeout).build();
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException exception) {
            throw new IllegalStateException("center-service did not answer", exception);
        }
    }
}
