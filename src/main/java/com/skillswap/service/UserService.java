package com.skillswap.service;

import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.model.dto.request.UserUpdateRequest;
import com.skillswap.model.dto.response.UserResponse;
import com.skillswap.model.entity.User;
import com.skillswap.repository.UserRepository;
import com.skillswap.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from).collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return UserResponse.from(user);
    }

    public UserResponse updateUser(Long id, UserUpdateRequest request, Long currentUserId) {
        if (!id.equals(currentUserId)) {
            throw new AccessDeniedException("You can only update your own profile");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (request.getName() != null) user.setName(request.getName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getLocation() != null) user.setLocation(request.getLocation());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());

        return UserResponse.from(userRepository.save(user));
    }

    public void deleteUser(Long id, Long currentUserId, String currentRole) {
        if (!id.equals(currentUserId) && !currentRole.equals("ADMIN")) {
            throw new AccessDeniedException("You can only delete your own account");
        }
        userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.deleteById(id);
    }

    public Double getAverageRating(Long userId) {
        return reviewRepository.findAverageRatingByUserId(userId);
    }
}
