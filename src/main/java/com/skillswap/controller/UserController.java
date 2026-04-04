package com.skillswap.controller;

import com.skillswap.model.dto.request.UserUpdateRequest;
import com.skillswap.model.dto.response.*;
import com.skillswap.repository.UserRepository;
import com.skillswap.service.UserService;
import com.skillswap.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.skillswap.model.entity.User;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    private Long getCurrentUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .map(User::getId).orElseThrow();
    }

    private String getCurrentUserRole(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .map(User::getRole).orElse("USER");
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllUsers()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", userService.updateUser(id, request, currentUserId)));
    }

    @PostMapping("/{id}/avatar")
    public ResponseEntity<ApiResponse<UserResponse>> uploadAvatar(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok("Avatar updated", userService.uploadAvatar(id, file, currentUserId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long currentUserId = getCurrentUserId(userDetails);
        String role = getCurrentUserRole(userDetails);
        userService.deleteUser(id, currentUserId, role);
        return ResponseEntity.ok(ApiResponse.ok("User deleted", null));
    }

    @GetMapping("/{id}/rating")
    public ResponseEntity<ApiResponse<Double>> getAverageRating(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getAverageRating(id)));
    }
}
