package com.skillswap.controller;

import com.skillswap.model.dto.response.*;
import com.skillswap.model.entity.User;
import com.skillswap.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final MatchRepository matchRepository;
    private final ReviewRepository reviewRepository;
    private final MessageRepository messageRepository;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll()
                .stream().map(UserResponse::from).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(users));
    }

    @PutMapping("/users/{id}/ban")
    public ResponseEntity<ApiResponse<UserResponse>> toggleBan(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setIsActive(!user.getIsActive());
        return ResponseEntity.ok(ApiResponse.ok(
                user.getIsActive() ? "User unbanned" : "User banned",
                UserResponse.from(userRepository.save(user))));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("User deleted", null));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers",    userRepository.count());
        stats.put("totalSkills",   skillRepository.count());
        stats.put("totalMatches",  matchRepository.count());
        stats.put("totalMessages", messageRepository.count());
        stats.put("totalReviews",  reviewRepository.count());
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }
}
