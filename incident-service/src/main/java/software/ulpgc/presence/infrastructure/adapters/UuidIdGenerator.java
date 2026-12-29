package software.ulpgc.presence.infrastructure.adapters;

import software.ulpgc.presence.architecture.ports.IdGenerator;

import java.util.UUID;

public class UuidIdGenerator implements IdGenerator {

    @Override
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
