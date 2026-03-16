package com.vonomarap.authservice.controller;

import com.vonomarap.authservice.dto.UserResponse;
import com.vonomarap.authservice.security.UserPrincipal;
import com.vonomarap.authservice.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users")
public class UserController {

    private final AuthService authService;

    @GetMapping("/me")
    public UserResponse currentUser(@AuthenticationPrincipal UserPrincipal principal) {
        return authService.currentUser(principal);
    }

    @GetMapping
    public List<UserResponse> getUsers() {
        return authService.allUsers();
    }
}
