package com.devtrack.auth;

import com.devtrack.common.AuthenticationFailedException;
import com.devtrack.common.ConflictException;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
                       JwtService jwtService, RefreshTokenService refreshTokens) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
    }

    @Transactional
    public AuthResult register(RegisterRequest request) {
        String email = normalise(request.email());
        if (users.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = users.save(new User(email, passwordEncoder.encode(request.password())));
        return start(user);
    }

    @Transactional
    public AuthResult login(LoginRequest request) {
        User user = users.findByEmail(normalise(request.email()))
                .filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
                .orElseThrow(() -> new AuthenticationFailedException("Invalid email or password"));
        return start(user);
    }

    // Deliberately NOT @Transactional: rotate() must be able to commit the revocation of a
    // stolen token even though it ends by throwing an exception.
    public AuthResult refresh(String refreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokens.rotate(refreshToken);
        User user = users.findById(rotation.userId())
                .orElseThrow(() -> new AuthenticationFailedException("Session expired, please sign in again"));
        return new AuthResult(jwtService.issue(user), rotation.refreshToken());
    }

    public void logout(String refreshToken) {
        refreshTokens.endSession(refreshToken);
    }

    private AuthResult start(User user) {
        return new AuthResult(jwtService.issue(user), refreshTokens.startSession(user.getId()));
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}