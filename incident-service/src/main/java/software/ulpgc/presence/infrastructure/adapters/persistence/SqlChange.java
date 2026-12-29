package software.ulpgc.presence.infrastructure.adapters.persistence;

public record SqlChange(String sql, Object... values) {
}
