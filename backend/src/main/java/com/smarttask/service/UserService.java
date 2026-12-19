package com.smarttask.service;

import com.smarttask.dto.Dtos.*;
import com.smarttask.entity.User;
import com.smarttask.exception.ApiExceptions.*;
import com.smarttask.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public UserService(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    private User get(Long id) { return users.findById(id).orElseThrow(() -> new NotFoundException("User not found")); }

    public UserRes me(Long id) { return UserRes.from(get(id)); }

    public UserRes update(Long id, ProfileReq r) {
        User u = get(id);
        u.name = r.name().trim();
        u.dailyGoal = r.dailyGoal();
        return UserRes.from(users.save(u));
    }

    public void changePassword(Long id, PasswordReq r) {
        User u = get(id);
        if (!encoder.matches(r.currentPassword(), u.passwordHash)) throw new BadRequestException("Current password is incorrect");
        u.passwordHash = encoder.encode(r.newPassword());
        users.save(u);
    }
}
