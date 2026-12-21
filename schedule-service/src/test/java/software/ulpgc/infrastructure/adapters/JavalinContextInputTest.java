package software.ulpgc.infrastructure.adapters;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class JavalinContextInputTest {
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = Javalin.create(config -> config.routes.put("/schedules/{id}", context -> {
            Operation.Input input = new JavalinContextInput(context);
            context.result(input.pathParam("id") + "|" + input.body() + "|" + input.header("X-Employee-Id").orElse("none")
                    + "|" + input.queryParam("date").orElse("none"));
        })).start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void readsPathParameterBodyHeaderAndQuery() throws Exception {
        HttpResponse<String> response = put("/schedules/abc?date=2027-05-03", "{\"type\":\"CONTINUOUS\"}", "employee-1");

        assertThat(response.body()).isEqualTo("abc|{\"type\":\"CONTINUOUS\"}|employee-1|2027-05-03");
    }

    @Test
    void missingHeaderAndQueryAreEmpty() throws Exception {
        HttpResponse<String> response = put("/schedules/abc", "", null);

        assertThat(response.body()).isEqualTo("abc||none|none");
    }

    private HttpResponse<String> put(String path, String body, String employeeId) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path))
                .PUT(HttpRequest.BodyPublishers.ofString(body));
        if (employeeId != null) request.header("X-Employee-Id", employeeId);
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
