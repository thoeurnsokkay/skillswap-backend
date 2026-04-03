package com.skillswap.service;

import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.model.dto.request.MatchRequest;
import com.skillswap.model.dto.response.MatchResponse;
import com.skillswap.model.dto.response.MatchSuggestionResponse;
import com.skillswap.model.dto.response.SkillResponse;
import com.skillswap.model.dto.response.UserResponse;
import com.skillswap.model.entity.*;
import com.skillswap.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    // ── Matching Algorithm ──────────────────────────────────────────────────
    public List<MatchSuggestionResponse> getSuggestions(Long currentUserId) {

        // ── DEBUG START ──────────────────────────────────────────────────────
        System.out.println("========================================");
        System.out.println("DEBUG getSuggestions()");
        System.out.println("Current User ID: " + currentUserId);

        List<Skill> myOffered = skillRepository.findByUserIdAndType(currentUserId, "OFFERED");
        List<Skill> myWanted  = skillRepository.findByUserIdAndType(currentUserId, "WANTED");

        System.out.println("My OFFERED skills count: " + myOffered.size());
        myOffered.forEach(s -> System.out.println("  OFFERED: " + s.getSkillName()));

        System.out.println("My WANTED skills count: " + myWanted.size());
        myWanted.forEach(s -> System.out.println("  WANTED: " + s.getSkillName()));
        // ── DEBUG END ────────────────────────────────────────────────────────

        Set<String> myOfferedNames = myOffered.stream()
                .map(s -> s.getSkillName().toLowerCase()).collect(Collectors.toSet());
        Set<String> myWantedNames  = myWanted.stream()
                .map(s -> s.getSkillName().toLowerCase()).collect(Collectors.toSet());

        // Already matched users
        List<Match> existingMatches = matchRepository.findAllByUserId(currentUserId);
        Set<Long> alreadyMatchedIds = new HashSet<>();
        for (Match m : existingMatches) {
            // Only block PENDING or ACCEPTED — allow re-match after REJECTED
            if (!m.getStatus().equals("REJECTED")) {
                alreadyMatchedIds.add(m.getUser1().getId());
                alreadyMatchedIds.add(m.getUser2().getId());
            }
        }
        alreadyMatchedIds.add(currentUserId);

        // Find all other users
        List<User> allUsers = userRepository.findAll().stream()
                .filter(u -> !alreadyMatchedIds.contains(u.getId()))
                .collect(Collectors.toList());

        // ── DEBUG ────────────────────────────────────────────────────────────
        System.out.println("Candidates to check: " + allUsers.size());
        allUsers.forEach(u -> System.out.println("  Candidate: " + u.getId() + " - " + u.getName()));
        // ── DEBUG ────────────────────────────────────────────────────────────

        List<MatchSuggestionResponse> suggestions = new ArrayList<>();

        for (User candidate : allUsers) {
            List<Skill> theirOffered = skillRepository.findByUserIdAndType(candidate.getId(), "OFFERED");
            List<Skill> theirWanted  = skillRepository.findByUserIdAndType(candidate.getId(), "WANTED");

            // ── DEBUG ────────────────────────────────────────────────────────
            System.out.println("--- Checking candidate: " + candidate.getName() + " (id=" + candidate.getId() + ")");
            System.out.println("    Their OFFERED: " + theirOffered.stream().map(Skill::getSkillName).collect(Collectors.toList()));
            System.out.println("    Their WANTED:  " + theirWanted.stream().map(Skill::getSkillName).collect(Collectors.toList()));
            // ── DEBUG ────────────────────────────────────────────────────────

            // Skills they offer that I want
            List<Skill> theyCanTeachMe = theirOffered.stream()
                    .filter(s -> myWantedNames.contains(s.getSkillName().toLowerCase()))
                    .collect(Collectors.toList());

            // Skills they want that I offer
            List<Skill> iCanTeachThem = theirWanted.stream()
                    .filter(s -> myOfferedNames.contains(s.getSkillName().toLowerCase()))
                    .collect(Collectors.toList());

            // ── DEBUG ────────────────────────────────────────────────────────
            System.out.println("    theyCanTeachMe: " + theyCanTeachMe.stream().map(Skill::getSkillName).collect(Collectors.toList()));
            System.out.println("    iCanTeachThem:  " + iCanTeachThem.stream().map(Skill::getSkillName).collect(Collectors.toList()));
            // ── DEBUG ────────────────────────────────────────────────────────

            // Only suggest if MUTUAL benefit exists
            if (!theyCanTeachMe.isEmpty() && !iCanTeachThem.isEmpty()) {
                int score = theyCanTeachMe.size() + iCanTeachThem.size();
                System.out.println("    ✅ MATCH FOUND with " + candidate.getName() + " score=" + score);
                suggestions.add(MatchSuggestionResponse.builder()
                        .user(UserResponse.from(candidate))
                        .theirOfferedSkills(theyCanTeachMe.stream().map(SkillResponse::from).collect(Collectors.toList()))
                        .theirWantedSkills(iCanTeachThem.stream().map(SkillResponse::from).collect(Collectors.toList()))
                        .matchScore(score)
                        .build());
            } else {
                System.out.println("    ❌ No mutual match with " + candidate.getName());
            }
        }

        System.out.println("Total suggestions: " + suggestions.size());
        System.out.println("========================================");

        // Sort by best score first
        suggestions.sort((a, b) -> b.getMatchScore() - a.getMatchScore());
        return suggestions;
    }

    // ── CRUD ────────────────────────────────────────────────────────────────
    public MatchResponse createMatch(MatchRequest.Create request, Long currentUserId) {
        if (request.getTargetUserId().equals(currentUserId)) {
            throw new IllegalArgumentException("Cannot match with yourself");
        }

        User user1 = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        User user2 = userRepository.findById(request.getTargetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found"));

        matchRepository.findExistingMatch(currentUserId, request.getTargetUserId())
                .ifPresent(m -> { throw new IllegalStateException("Match already exists"); });

        Skill skill1 = request.getSkill1Id() != null ?
                skillRepository.findById(request.getSkill1Id()).orElse(null) : null;
        Skill skill2 = request.getSkill2Id() != null ?
                skillRepository.findById(request.getSkill2Id()).orElse(null) : null;

        Match match = Match.builder()
                .user1(user1).user2(user2)
                .skill1(skill1).skill2(skill2)
                .status("PENDING")
                .build();

        return MatchResponse.from(matchRepository.save(match));
    }

    public List<MatchResponse> getMyMatches(Long userId, String status) {
        List<Match> matches = status != null ?
                matchRepository.findByUserIdAndStatus(userId, status.toUpperCase()) :
                matchRepository.findAllByUserId(userId);
        return matches.stream().map(MatchResponse::from).collect(Collectors.toList());
    }

    public MatchResponse getMatchById(Long matchId, Long currentUserId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        if (!match.getUser1().getId().equals(currentUserId) &&
            !match.getUser2().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Not a participant of this match");
        }
        return MatchResponse.from(match);
    }

    public MatchResponse updateMatchStatus(Long matchId, String status, Long currentUserId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        // Only user2 (the receiver) can accept/reject
        if (!match.getUser2().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Only the match recipient can accept or reject");
        }

        match.setStatus(status.toUpperCase());
        return MatchResponse.from(matchRepository.save(match));
    }
}