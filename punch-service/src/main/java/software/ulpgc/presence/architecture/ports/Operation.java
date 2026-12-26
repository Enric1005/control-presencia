package software.ulpgc.presence.architecture.ports;

import java.util.Optional;

public interface Operation {
    Output execute(Input input);

    interface Input {
        String body();

        String pathParam(String name);

        Optional<String> queryParam(String name);

        Optional<String> header(String name);
    }

    record Output(int status, String body) {
        private static final int ok = 200;
        private static final int badRequest = 400;
        private static final int unavailable = 503;

        public static Output ok(String body) {
            return new Output(ok, body);
        }

        public static Output unavailable(String reason) {
            return new Output(unavailable, reason);
        }

        public boolean isSuccessful() {
            return status < badRequest;
        }
    }
}
