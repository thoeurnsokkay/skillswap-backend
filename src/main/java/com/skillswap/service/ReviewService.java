package com.skillswap.service;

import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.model.dto.request.ReviewRequest;
import com.skillswap.model.dto.response.ReviewResponse;
import com.skillswap.model.entity.*;
import com.skillswap.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    public ReviewResponse createReview(ReviewRequest.Create request, Long currentUserId) {
        Match match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        if (!match.getStatus().equals("ACCEPTED")) {
            throw new IllegalStateException("Can only review after match is accepted");
        }

        if (!match.getUser1().getId().equals(currentUserId) &&
            !match.getUser2().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You are not part of this match");
        }

        if (reviewRepository.existsByReviewerIdAndRevieweeIdAndMatchId(
                currentUserId, request.getRevieweeId(), request.getMatchId())) {
            throw new IllegalStateException("You already reviewed this user for this match");
        }

        User reviewer = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found"));
        User reviewee = userRepository.findById(request.getRevieweeId())
                .orElseThrow(() -> new ResourceNotFoundException("Reviewee not found"));

        Review review = Review.builder()
                .reviewer(reviewer).reviewee(reviewee).match(match)
                .rating(request.getRating()).comment(request.getComment())
                .build();

        return ReviewResponse.from(reviewRepository.save(review));
    }

    public List<ReviewResponse> getReviewsForUser(Long userId) {
        return reviewRepository.findByRevieweeId(userId)
                .stream().map(ReviewResponse::from).collect(Collectors.toList());
    }

    public void deleteReview(Long reviewId, Long currentUserId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        if (!review.getReviewer().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only delete your own reviews");
        }
        reviewRepository.deleteById(reviewId);
    }
}
