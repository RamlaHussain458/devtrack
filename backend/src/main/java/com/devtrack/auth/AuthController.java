package com.devtrack.auth;

import com.devtrack.common.AuthenticationFailedException;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService service;
    private final RefreshCookies cookies;

    public AuthController(AuthService service, RefreshCookies cookies) {
        this.service = service;
        this.cookies = cookies;
    }

    @PostMapping("/register")
    ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return respond(HttpStatus.CREATED, service.register(request));
    }

    @PostMapping("/login")
    ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return respond(HttpStatus.OK, service.login(request));
    }

    @PostMapping("/refresh")
    ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = RefreshCookies.NAME, required = false) String refreshToken,
            @RequestHeader(name = "X-Requested-With", required = false) String requestedWith) {
        requireOwnFrontend(requestedWith);
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AuthenticationFailedException("Not signed in");
        }
        return respond(HttpStatus.OK, service.refresh(refreshToken));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(
            @CookieValue(name = RefreshCookies.NAME, required = false) String refreshToken,
            @RequestHeader(name = "X-Requested-With", required = false) String requestedWith) {
        requireOwnFrontend(requestedWith);
        if (refreshToken != null && !refreshToken.isBlank()) {
            service.logout(refreshToken);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.clear().toString())
                .build();
    }

    private ResponseEntity<AuthResponse> respond(HttpStatus status, AuthResult result) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookies.issue(result.refreshToken()).toString())
                .body(result.response());
    }

    // Another website cannot add a custom header to a request it sends from the user's browser,
    // so this blocks forged cross-site calls to the two cookie-based endpoints.
    private static void requireOwnFrontend(String requestedWith) {
        if (!"devtrack".equals(requestedWith)) {
            throw new AuthenticationFailedException("Missing request header");
        }
    }
}