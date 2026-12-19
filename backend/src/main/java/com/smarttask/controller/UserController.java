package com.smarttask.controller;

import com.smarttask.dto.Dtos.*;
import com.smarttask.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }

    @GetMapping
    public UserRes me(@AuthenticationPrincipal Long uid) { return service.me(uid); }
    @PutMapping
    public UserRes update(@AuthenticationPrincipal Long uid, @Valid @RequestBody ProfileReq r) { return service.update(uid, r); }
    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void password(@AuthenticationPrincipal Long uid, @Valid @RequestBody PasswordReq r) { service.changePassword(uid, r); }
}
