package com.devtrack.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devtrack.MutableClock;
import com.devtrack.TestClockConfiguration;
import com.devtrack.TestcontainersConfiguration;
import com.devtrack.common.AuthenticationFailedException;
import com.devtrack.common.ConflictException;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import({TestcontainersConfiguration.class, TestClockConfiguration.class})
@Transactional
class AuthServiceTest {

    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "correct-horse-battery";

    @Autowired
    AuthService auth;

    @Autowired
    MutableClock clock;

    @Test
    void registeredUserCanLogInWithAnyEmailCase() {
        AuthResult registered = auth.register(new RegisterRequest("Test@Example.com", PASSWORD));
        AuthResult loggedIn = auth.login(new LoginRequest(EMAIL, PASSWORD));

        assertThat(registered.response().email()).isEqualTo(EMAIL);
        assertThat(loggedIn.response().token()).isNotBlank();
        assertThat(loggedIn.refreshToken()).isNotBlank();
    }

    @Test
    void duplicateEmailIsRejected() {
        auth.register(new RegisterRequest(EMAIL, PASSWORD));

        assertThatThrownBy(() -> auth.register(new RegisterRequest("TEST@example.com", "another-password")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void wrongPasswordIsRejected() {
        auth.register(new RegisterRequest(EMAIL, PASSWORD));

        assertThatThrownBy(() -> auth.login(new LoginRequest(EMAIL, "wrong-password-here")))
                .isInstanceOf(AuthenticationFailedException.class);
    }

    @Test
    void refreshGivesANewRefreshTokenForTheSameUser() {
        AuthResult first = auth.register(new RegisterRequest(EMAIL, PASSWORD));

        AuthResult second = auth.refresh(first.refreshToken());

        assertThat(second.refreshToken()).isNotEqualTo(first.refreshToken());
        assertThat(second.response().email()).isEqualTo(EMAIL);
    }

    @Test
    void usingATokenTwiceRightAwayFailsButKeepsTheSession() {
        AuthResult first = auth.register(new RegisterRequest(EMAIL, PASSWORD));
        AuthResult second = auth.refresh(first.refreshToken());

        assertThatThrownBy(() -> auth.refresh(first.refreshToken()))
                .isInstanceOf(AuthenticationFailedException.class);
        assertThat(auth.refresh(second.refreshToken()).response().email()).isEqualTo(EMAIL);
    }

    @Test
    void reusingAnOldTokenLaterRevokesTheWholeSession() {
        AuthResult first = auth.register(new RegisterRequest(EMAIL, PASSWORD));
        AuthResult second = auth.refresh(first.refreshToken());
        clock.advance(Duration.ofMinutes(1));

        assertThatThrownBy(() -> auth.refresh(first.refreshToken()))
                .isInstanceOf(AuthenticationFailedException.class);
        assertThatThrownBy(() -> auth.refresh(second.refreshToken()))
                .isInstanceOf(AuthenticationFailedException.class);
    }

    @Test
    void loggingOutEndsTheSession() {
        AuthResult first = auth.register(new RegisterRequest(EMAIL, PASSWORD));

        auth.logout(first.refreshToken());

        assertThatThrownBy(() -> auth.refresh(first.refreshToken()))
                .isInstanceOf(AuthenticationFailedException.class);
    }

    @Test
    void anExpiredRefreshTokenIsRejected() {
        AuthResult first = auth.register(new RegisterRequest(EMAIL, PASSWORD));
        clock.advance(Duration.ofDays(15));

        assertThatThrownBy(() -> auth.refresh(first.refreshToken()))
                .isInstanceOf(AuthenticationFailedException.class);
    }
}