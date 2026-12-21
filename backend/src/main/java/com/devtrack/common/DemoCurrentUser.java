package com.devtrack.common;

import org.springframework.stereotype.Component;

@Component
class DemoCurrentUser implements CurrentUser {
    @Override
    public Long id() {
        return 1L; // the demo user; replaced by the logged-in user in Part 4
    }
}