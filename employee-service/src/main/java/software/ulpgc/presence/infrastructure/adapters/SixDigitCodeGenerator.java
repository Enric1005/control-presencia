package software.ulpgc.presence.infrastructure.adapters;

import software.ulpgc.presence.architecture.ports.IdGenerator;

import java.security.SecureRandom;

public class SixDigitCodeGenerator implements IdGenerator {
    private static final int codeCount = 1_000_000;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String generate() {
        return "%06d".formatted(random.nextInt(codeCount));
    }
}
