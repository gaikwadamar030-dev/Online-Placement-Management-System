package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.config.SecurityConfig;
import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

// Business logic for auth features.
@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder encoder) {
        this.users = users;
        this.passwords = passwords;
        this.encoder = encoder;
    }

    @Transactional
    public Map<String, Object> register(Map<String, Object> b) {
        String email = required(b, "email", 180).toLowerCase(Locale.ROOT),
                role = required(b, "role", 20),
                pass = required(b, "password", 72);
        if (!Set.of("STUDENT", "COMPANY").contains(role)
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || pass.length() < 8)
            throw error(
                    HttpStatus.BAD_REQUEST,
                    "Valid email, student/company role and 8-character password required");
        if (users.findByEmail(email).isPresent())
            throw error(HttpStatus.CONFLICT, "Email already registered");
        User u = new User();
        u.name = required(b, "name", 150);
        u.email = email;
        u.role = role;
        u.passwordHash = passwords.encode(pass);
        u.approved = role.equals("STUDENT");
        users.save(u);
        return Map.of(
                "message",
                u.approved
                        ? "Account created. Sign in."
                        : "Company registered. Admin approval required.");
    }

    public Map<String, Object> login(Map<String, Object> b) {
        User u = users.findByEmail(str(b, "email").toLowerCase(Locale.ROOT)).orElse(null);
        if (u == null
                || !passwords.matches(str(b, "password"), u.passwordHash)
                || !u.role.equals(str(b, "role")))
            throw error(HttpStatus.UNAUTHORIZED, "Incorrect email, password or role");
        if (!u.active || !u.approved)
            throw error(HttpStatus.FORBIDDEN, "Account inactive or awaiting approval");
        return Map.of("token", SecurityConfig.issue(encoder, u), "user", u);
    }
}
