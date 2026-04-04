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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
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

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String email = request.getEmail().trim();
            if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email already in use");
            }
            user.setEmail(email);
        }

        if (request.getName() != null) user.setName(request.getName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getLocation() != null) user.setLocation(request.getLocation());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());

        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse uploadAvatar(Long id, MultipartFile file, Long currentUserId) {
        if (!id.equals(currentUserId)) {
            throw new AccessDeniedException("You can only update your own profile");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        try {
            Path uploadDir = Paths.get("uploads", "avatars");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String original = file.getOriginalFilename() == null ? "avatar" : file.getOriginalFilename();
            String ext = "";
            int dot = original.lastIndexOf('.');
            if (dot >= 0) {
                ext = original.substring(dot);
            }

            String saved = UUID.randomUUID().toString() + ext;
            Path target = uploadDir.resolve(saved);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            user.setAvatarUrl("/uploads/avatars/" + saved);
            return UserResponse.from(userRepository.save(user));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to upload avatar");
        }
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
