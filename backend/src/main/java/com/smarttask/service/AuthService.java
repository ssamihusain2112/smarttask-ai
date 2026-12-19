package com.smarttask.service;

import com.smarttask.dto.Dtos.*;
import com.smarttask.entity.User;
import com.smarttask.exception.ApiExceptions.*;
import com.smarttask.repository.UserRepository;
import com.smarttask.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    public AuthRes register(RegisterReq r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ConflictException("An account with this email already exists");
        User u = new User();
        u.name = r.name().trim();
        u.email = email;
        u.passwordHash = encoder.encode(r.password());   // BCrypt, never plain text
        users.save(u);
        return new AuthRes(jwt.generate(u.id), UserRes.from(u));
    }

    public AuthRes login(LoginReq r) {
        // Same message for unknown email and wrong password so accounts cannot be probed.
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .filter(x -> encoder.matches(r.password(), x.passwordHash))
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        return new AuthRes(jwt.generate(u.id), UserRes.from(u));
    }
}
