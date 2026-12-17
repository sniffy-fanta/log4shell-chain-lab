package com.team_b.portal.controller;

import com.team_b.portal.domain.User;
import com.team_b.portal.dto.ResetPasswordRequest;
import com.team_b.portal.dto.ResetPasswordResponse;
import com.team_b.portal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserApiController {
    private final UserService userService;

    @PostMapping("/login")
    public User login(@RequestBody User request) {
        return userService.login(request.getUsername(), request.getPassword());
    }

    @PostMapping
    public boolean signup(@RequestBody User user) {
        return userService.signup(user);
    }

    @PutMapping("/{id}")
    public boolean updateProfile(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        return userService.updateProfile(user);
    }

    @DeleteMapping("/{id}")
    public boolean leave(@PathVariable Long id) {
        return userService.leave(id);
    }

    @PostMapping("/reset-password")
    public ResetPasswordResponse resetPassword(@RequestBody ResetPasswordRequest request) {
        return new ResetPasswordResponse(
                userService.resetPassword(request.getUsername(), request.getEmail())
        );
    }
}
