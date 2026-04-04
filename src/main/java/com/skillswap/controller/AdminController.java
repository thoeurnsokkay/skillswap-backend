package com.skillswap.controller;

import com.skillswap.model.dto.request.AdminUserCreateRequest;
import com.skillswap.model.dto.request.AdminSkillCreateRequest;
import com.skillswap.model.dto.request.AdminUserUpdateRequest;
import com.skillswap.model.dto.response.*;
import com.skillswap.model.entity.Skill;
import com.skillswap.model.entity.User;
import com.skillswap.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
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
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll()
                .stream().map(UserResponse::from).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(users));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody AdminUserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + request.getEmail());
        }

        String role = request.getRole() == null ? "USER" : request.getRole().toUpperCase(Locale.ENGLISH);
        if (!role.equals("USER") && !role.equals("ADMIN")) {
            throw new IllegalArgumentException("Invalid role. Allowed values: USER, ADMIN");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .bio(request.getBio())
                .location(request.getLocation())
                .isActive(request.getIsActive() == null ? Boolean.TRUE : request.getIsActive())
                .build();

        return ResponseEntity.ok(ApiResponse.ok("User created", UserResponse.from(userRepository.save(user))));
    }

    @PutMapping("/users/{id}/ban")
    public ResponseEntity<ApiResponse<UserResponse>> toggleBan(@PathVariable Long id,
                                                               @AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User currentAdmin = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        if (currentAdmin.getId().equals(id)) {
            throw new IllegalArgumentException("You cannot ban your own account");
        }

        boolean currentlyActive = !Boolean.FALSE.equals(user.getIsActive());
        user.setIsActive(!currentlyActive);
        return ResponseEntity.ok(ApiResponse.ok(
                user.getIsActive() ? "User unbanned" : "User banned",
                UserResponse.from(userRepository.save(user))));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(@PathVariable Long id,
                                                                @RequestBody AdminUserUpdateRequest request,
                                                                @AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User currentAdmin = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        if (currentAdmin.getId().equals(id) && Boolean.FALSE.equals(request.getIsActive())) {
            throw new IllegalArgumentException("You cannot deactivate your own account");
        }

        if (request.getName() != null) user.setName(request.getName());
        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Email already in use: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        if (request.getRole() != null) {
            String normalizedRole = request.getRole().toUpperCase(Locale.ENGLISH);
            if (!normalizedRole.equals("USER") && !normalizedRole.equals("ADMIN")) {
                throw new IllegalArgumentException("Invalid role. Allowed values: USER, ADMIN");
            }
            user.setRole(normalizedRole);
        }
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getLocation() != null) user.setLocation(request.getLocation());
        if (request.getIsActive() != null) user.setIsActive(request.getIsActive());

        return ResponseEntity.ok(ApiResponse.ok("User updated", UserResponse.from(userRepository.save(user))));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id,
                                                        @AuthenticationPrincipal UserDetails principal) {
        User currentAdmin = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        if (currentAdmin.getId().equals(id)) {
            throw new IllegalArgumentException("You cannot delete your own account");
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("User deleted", null));
    }

    @PostMapping("/skills")
    public ResponseEntity<ApiResponse<SkillResponse>> createSkillForUser(@Valid @RequestBody AdminSkillCreateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Skill skill = Skill.builder()
                .user(user)
                .skillName(request.getSkillName())
                .category(request.getCategory())
                .type(request.getType())
                .level(request.getLevel())
                .moderationStatus("PENDING")
                .build();

        Skill saved = skillRepository.save(skill);
        return ResponseEntity.ok(ApiResponse.ok("Skill created", SkillResponse.from(saved)));
    }

    @PutMapping("/skills/{id}/approve")
    public ResponseEntity<ApiResponse<SkillResponse>> approveSkill(@PathVariable Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setModerationStatus("ACTIVE");
        Skill saved = skillRepository.save(skill);
        return ResponseEntity.ok(ApiResponse.ok("Skill approved", SkillResponse.from(saved)));
    }

    @PutMapping("/skills/{id}/archive")
    public ResponseEntity<ApiResponse<SkillResponse>> archiveSkill(@PathVariable Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setModerationStatus("ARCHIVED");
        Skill saved = skillRepository.save(skill);
        return ResponseEntity.ok(ApiResponse.ok("Skill archived", SkillResponse.from(saved)));
    }

    @PutMapping("/skills/{id}/restore")
    public ResponseEntity<ApiResponse<SkillResponse>> restoreSkill(@PathVariable Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setModerationStatus("PENDING");
        Skill saved = skillRepository.save(skill);
        return ResponseEntity.ok(ApiResponse.ok("Skill restored to pending", SkillResponse.from(saved)));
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

    @GetMapping("/user-growth")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserGrowth(
            @RequestParam(defaultValue = "6") int months) {
        int safeMonths = Math.min(Math.max(months, 1), 24);
        LocalDate startMonth = LocalDate.now().withDayOfMonth(1).minusMonths(safeMonths - 1L);
        LocalDateTime fromDate = startMonth.atStartOfDay();

        List<UserRepository.MonthlySignupCount> rows = userRepository.countUserRegistrationsByMonth(fromDate);
        Map<YearMonth, Long> countByMonth = new HashMap<>();
        for (UserRepository.MonthlySignupCount row : rows) {
            YearMonth ym = YearMonth.of(row.getYear(), row.getMonth());
            countByMonth.put(ym, row.getTotal());
        }

        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (int i = 0; i < safeMonths; i++) {
            YearMonth ym = YearMonth.from(startMonth.plusMonths(i));
            labels.add(ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase(Locale.ENGLISH));
            values.add(countByMonth.getOrDefault(ym, 0L));
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("labels", labels);
        payload.put("values", values);
        return ResponseEntity.ok(ApiResponse.ok(payload));
    }
}
