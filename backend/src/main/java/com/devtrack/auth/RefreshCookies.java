package com.devtrack.auth;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
class RefreshCookies {

    static final String NAME = "devtrack_refresh";

    private final Duration maxAge;
    private final boolean secure;
    private final String sameSite;

    RefreshCookies(@Value("${app.security.refresh-ttl-days:14}") long ttlDays,
                   @Value("${app.security.cookie-secure:false}") boolean secure,
                   @Value("${app.security.cookie-same-site:Strict}") String sameSite) {
        this.maxAge = Duration.ofDays(ttlDays);
        this.secure = secure;
        this.sameSite = sameSite;
    }

    ResponseCookie issue(String token) {
        return build(token, maxAge);
    }

    ResponseCookie clear() {
        return build("", Duration.ZERO);
    }

    private ResponseCookie build(String value, Duration age) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path("/api/v1/auth")
                .maxAge(age)
                .build();
    }
}