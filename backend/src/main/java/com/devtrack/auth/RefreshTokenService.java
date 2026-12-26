package com.devtrack.auth;

import com.devtrack.common.AuthenticationFailedException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RefreshTokenService {

    // Two browser tabs can refresh at almost the same moment. A token that was replaced
    // only seconds ago is treated as a harmless race, not as theft.
    private static final Duration REUSE_GRACE = Duration.ofSeconds(10);
    private static final String EXPIRED = "Session expired, please sign in again";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository repository;
    private final Clock clock;
    private final Duration timeToLive;

    RefreshTokenService(RefreshTokenRepository repository, Clock clock,
                        @Value("${app.security.refresh-ttl-days:14}") long ttlDays) {
        this.repository = repository;
        this.clock = clock;
        this.timeToLive = Duration.ofDays(ttlDays);
    }

    /** Starts a new session family and returns the raw token for the cookie. */
    @Transactional
    String startSession(Long userId) {
        return save(userId, UUID.randomUUID());
    }

    /**
     * Swaps a valid token for a new one in the same family.
     * noRollbackFor: when an old token is reused, we revoke the family and then throw.
     * Without this flag the exception would undo the revocation.
     */
    @Transactional(noRollbackFor = AuthenticationFailedException.class)
    Rotation rotate(String rawToken) {
        Instant now = clock.instant();
        RefreshToken current = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new AuthenticationFailedException(EXPIRED));

        if (current.getRevokedAt() != null) {
            boolean justReplaced = current.getRevokedAt().plus(REUSE_GRACE).isAfter(now);
            if (!justReplaced) {
                // An old token came back much later: assume it was stolen and end the whole session
                repository.revokeFamily(current.getFamilyId(), now);
            }
            throw new AuthenticationFailedException(EXPIRED);
        }
        if (!current.getExpiresAt().isAfter(now)) {
            throw new AuthenticationFailedException(EXPIRED);
        }

        current.revoke(now);
        String next = save(current.getUserId(), current.getFamilyId());
        return new Rotation(current.getUserId(), next);
    }

    /** Logout: cancels every token of the session. */
    @Transactional
    void endSession(String rawToken) {
        repository.findByTokenHash(hash(rawToken))
                .ifPresent(token -> repository.revokeFamily(token.getFamilyId(), clock.instant()));
    }

    private String save(Long userId, UUID familyId) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Instant now = clock.instant();
        repository.save(new RefreshToken(userId, familyId, hash(raw), now, now.plus(timeToLive)));
        return raw;
    }

    private static String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    record Rotation(Long userId, String refreshToken) {
    }
}