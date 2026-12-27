package com.devtrack.auth;

// What the service hands the controller: the JSON body, plus the refresh token that goes into the cookie
public record AuthResult(AuthResponse response, String refreshToken) {
}