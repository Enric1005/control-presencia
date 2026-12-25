package software.ulpgc.infrastructure.adapters.persistence;

import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;

final class TestDatabase {

    private TestDatabase() {
    }

    static MySqlDatabase connect() {
        String url = System.getenv("MYSQL_URL");
        if (!url.endsWith("_test")) throw new IllegalArgumentException("MYSQL_URL must be a _test schema");
        return new MySqlDatabase(url, System.getenv("MYSQL_USER"), System.getenv("MYSQL_PASSWORD"));
    }
}
