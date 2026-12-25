package software.ulpgc.presence.infrastructure.adapters;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ServiceClient {
    private static final Duration timeout = Duration.ofSeconds(5);
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build();
    private final String serviceUrl;

    public ServiceClient(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }

    public HttpResponse<String> get(String path) {
        return send(requestTo(path).build());
    }

    public HttpResponse<String> post(String path, String body) {
        return send(requestTo(path).POST(HttpRequest.BodyPublishers.ofString(body)).build());
    }

    public IllegalStateException unexpected(HttpResponse<String> answer) {
        return new IllegalStateException(answer.uri() + " answered " + answer.statusCode());
    }

    private HttpRequest.Builder requestTo(String path) {
        return HttpRequest.newBuilder(URI.create(serviceUrl + path)).timeout(timeout);
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException exception) {
            throw new IllegalStateException(request.uri() + " did not answer", exception);
        }
    }
}
