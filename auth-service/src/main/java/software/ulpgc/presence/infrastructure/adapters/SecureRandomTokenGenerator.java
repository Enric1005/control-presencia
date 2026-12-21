package software.ulpgc.presence.infrastructure.adapters;

import software.ulpgc.presence.architecture.ports.TokenGenerator;

import java.security.SecureRandom;
import java.util.Base64;

public class SecureRandomTokenGenerator implements TokenGenerator {
    private static final int tokenBytes = 32;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String generate() {
        byte[] token = new byte[tokenBytes];
        random.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }
}
