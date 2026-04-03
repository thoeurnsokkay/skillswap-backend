package com.skillswap.controller;

import com.skillswap.model.dto.request.MatchRequest;
import com.skillswap.model.dto.response.*;
import com.skillswap.model.entity.User;
import com.skillswap.repository.UserRepository;
import com.skillswap.service.MatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final UserRepository userRepository;

    private Long getCurrentUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .map(User::getId).orElseThrow();
    }

    // @GetMapping("/suggestions")
    // public ResponseEntity<ApiResponse<List<MatchSuggestionResponse>>> getSuggestions(
    //         @AuthenticationPrincipal UserDetails userDetails) {
    //     Long userId = getCurrentUserId(userDetails);
    //     return ResponseEntity.ok(ApiResponse.ok(matchService.getSuggestions(userId)));
    // }

@GetMapping("/suggestions")
public ResponseEntity<ApiResponse<List<MatchSuggestionResponse>>> getSuggestions(
        @AuthenticationPrincipal UserDetails userDetails) {
    Long userId = getCurrentUserId(userDetails);
    System.out.println(">>> EMAIL: " + userDetails.getUsername());
    System.out.println(">>> CURRENT USER ID: " + userId);
    return ResponseEntity.ok(ApiResponse.ok(matchService.getSuggestions(userId)));
}

    @PostMapping
    public ResponseEntity<ApiResponse<MatchResponse>> createMatch(
            @Valid @RequestBody MatchRequest.Create request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Match request sent", matchService.createMatch(request, userId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MatchResponse>>> getMyMatches(
            @RequestParam(required = false) String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok(matchService.getMyMatches(userId, status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MatchResponse>> getMatchById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok(matchService.getMatchById(id, userId)));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<MatchResponse>> acceptMatch(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok("Match accepted", matchService.updateMatchStatus(id, "ACCEPTED", userId)));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<MatchResponse>> rejectMatch(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok("Match rejected", matchService.updateMatchStatus(id, "REJECTED", userId)));
    }
}
