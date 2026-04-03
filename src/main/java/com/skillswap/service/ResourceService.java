// package com.skillswap.service;

// import com.skillswap.model.entity.Resource;
// import com.skillswap.model.dto.response.ResourceResponse;
// import com.skillswap.repository.ResourceRepository;
// import lombok.RequiredArgsConstructor;
// import org.springframework.stereotype.Service;
// import org.springframework.web.multipart.MultipartFile;

// import java.io.IOException;
// import java.nio.file.*;
// import java.time.LocalDateTime;
// import java.util.List;
// import java.util.UUID;
// import java.util.stream.Collectors;

// @Service
// @RequiredArgsConstructor
// public class ResourceService {

//     private final ResourceRepository resourceRepository;

//     // ── Get all resources for a match ─────────────────────────────────────────
//     public List<ResourceResponse> getByMatchId(Long matchId) {
//         return resourceRepository.findByMatchId(matchId)
//                 .stream()
//                 .map(this::toResponse)
//                 .collect(Collectors.toList());
//     }

//     // ── Upload file + save to DB ───────────────────────────────────────────────
//     public ResourceResponse upload(
//             MultipartFile file,
//             Long matchId,
//             Long uploaderId
//     ) throws IOException {

//         // 1. Create uploads folder if not exist
//         Path uploadPath = Paths.get("uploads");
//         if (!Files.exists(uploadPath)) {
//             Files.createDirectories(uploadPath);
//         }

//         // 2. Generate unique file name
//         String uniqueFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

//         // 3. Save file to uploads folder
//         Files.copy(file.getInputStream(), uploadPath.resolve(uniqueFileName));

//         // 4. Save info to database
//         Resource resource = new Resource();
//         resource.setMatchId(matchId);
//         resource.setUploaderId(uploaderId);
//         resource.setFileName(file.getOriginalFilename());
//         resource.setFileUrl("/uploads/" + uniqueFileName);
//         resource.setFileType(file.getContentType());
//         resource.setFileSize(String.format("%.1f MB", file.getSize() / 1048576.0));
//         resource.setCreatedAt(LocalDateTime.now());

//         return toResponse(resourceRepository.save(resource));
//     }

//     // ── Delete resource ────────────────────────────────────────────────────────
//     public void delete(Long id) throws IOException {
//         Resource resource = resourceRepository.findById(id)
//                 .orElseThrow(() -> new RuntimeException("Resource not found"));

//         // Delete file from uploads folder
//         Path filePath = Paths.get(resource.getFileUrl().substring(1));
//         if (Files.exists(filePath)) {
//             Files.delete(filePath);
//         }

//         // Delete from database
//         resourceRepository.deleteById(id);
//     }

//     // ── Map Entity to Response ─────────────────────────────────────────────────
//     private ResourceResponse toResponse(Resource r) {
//         ResourceResponse res = new ResourceResponse();
//         res.setId(r.getId());
//         res.setMatchId(r.getMatchId());
//         res.setUploaderId(r.getUploaderId());
//         res.setFileName(r.getFileName());
//         res.setFileUrl(r.getFileUrl());
//         res.setFileType(r.getFileType());
//         res.setFileSize(r.getFileSize());
//         res.setCreatedAt(r.getCreatedAt());
//         return res;
//     }

//     // ResourceService.java — បន្ថែម method នេះ
//     public List<ResourceResponse> getByUploaderId(Long uploaderId) {
//         return resourceRepository.findByUploaderId(uploaderId)
//                 .stream()
//                 .map(this::toResponse)
//                 .collect(Collectors.toList());
//     }
// }


package com.skillswap.service;

import com.skillswap.model.entity.Resource;
import com.skillswap.model.entity.Match;
import com.skillswap.model.dto.response.ResourceResponse;
import com.skillswap.repository.MatchRepository;
import com.skillswap.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final MatchRepository matchRepository;

    // ── Get all resources for a match ─────────────────────────────────────────
    public List<ResourceResponse> getByMatchId(Long matchId) {
        return resourceRepository.findByMatchId(matchId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Upload file + save to DB ───────────────────────────────────────────────
    // public ResourceResponse upload(
    //         MultipartFile file,
    //         Long matchId,
    //         Long uploaderId
    // ) throws IOException {

    //     // 1. Create uploads folder if not exist
    //     Path uploadPath = Paths.get("uploads");
    //     if (!Files.exists(uploadPath)) {
    //         Files.createDirectories(uploadPath);
    //     }

    //     // 2. Get file extension
    //     String original = file.getOriginalFilename();
    //     String extension = "";
    //     if (original != null && original.contains(".")) {
    //         extension = original.substring(original.lastIndexOf("."));
    //     }

    //     // 3. UUID only filename — no Khmer/Unicode characters
    //     String uuidFileName = UUID.randomUUID() + extension;

    //     // 4. Save file to uploads folder
    //     Files.copy(file.getInputStream(), uploadPath.resolve(uuidFileName));

    //     // 5. Save info to database
    //     Resource resource = new Resource();
    //     resource.setMatchId(matchId);
    //     resource.setUploaderId(uploaderId);
    //     resource.setFileName(original);                  // show original Khmer name
    //     resource.setFileUrl("/uploads/" + uuidFileName); // clean URL for browser
    //     resource.setFileType(file.getContentType());
    //     resource.setFileSize(String.format("%.1f MB", file.getSize() / 1048576.0));
    //     resource.setCreatedAt(LocalDateTime.now());

    //     return toResponse(resourceRepository.save(resource));
    // }

    public ResourceResponse upload(
        MultipartFile file,
        Long matchId,
        Long uploaderId
) throws IOException {

    Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));

    boolean isParticipant = match.getUser1().getId().equals(uploaderId) || match.getUser2().getId().equals(uploaderId);
    if (!isParticipant) {
        throw new AccessDeniedException("You can only upload resources to your own match");
    }
    if (!"ACCEPTED".equalsIgnoreCase(match.getStatus())) {
        throw new IllegalStateException("Resources can only be uploaded to accepted matches");
    }

    Path uploadPath = Paths.get("uploads");
    if (!Files.exists(uploadPath)) {
        Files.createDirectories(uploadPath);
    }

    String original = file.getOriginalFilename();
    String extension = "";
    if (original != null && original.contains(".")) {
        extension = original.substring(original.lastIndexOf("."));
    }

    String uuidFileName = UUID.randomUUID() + extension;
    Files.copy(file.getInputStream(), uploadPath.resolve(uuidFileName));

    // ✅ Fix fileSize
    long bytes = file.getSize();
    String fileSize;
    if (bytes >= 1048576) {
        fileSize = String.format("%.1f MB", bytes / 1048576.0);
    } else {
        fileSize = String.format("%.0f KB", bytes / 1024.0);
    }

    Resource resource = new Resource();
    resource.setMatchId(matchId);
    resource.setUploaderId(uploaderId);
    resource.setFileName(original);
    resource.setFileUrl("/uploads/" + uuidFileName);
    resource.setFileType(file.getContentType());
    resource.setFileSize(fileSize); // ✅
    resource.setCreatedAt(LocalDateTime.now());

    return toResponse(resourceRepository.save(resource));
}

    // ── Delete resource ────────────────────────────────────────────────────────
    public void delete(Long id, Long currentUserId, String currentRole) throws IOException {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        boolean isOwner = resource.getUploaderId() != null && resource.getUploaderId().equals(currentUserId);
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole);
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You can only delete your own resources");
        }

        // Delete file from uploads folder
        Path filePath = Paths.get(resource.getFileUrl().substring(1));
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }

        // Delete from database
        resourceRepository.deleteById(id);
    }

    // ── Map Entity to Response ─────────────────────────────────────────────────
    private ResourceResponse toResponse(Resource r) {
        ResourceResponse res = new ResourceResponse();
        res.setId(r.getId());
        res.setMatchId(r.getMatchId());
        res.setUploaderId(r.getUploaderId());
        res.setFileName(r.getFileName());
        res.setFileUrl(r.getFileUrl());
        res.setFileType(r.getFileType());
        res.setFileSize(r.getFileSize());
        res.setCreatedAt(r.getCreatedAt());
        return res;
    }

    // ── Get all resources by uploader ──────────────────────────────────────────
    public List<ResourceResponse> getByUploaderId(Long uploaderId) {
        return resourceRepository.findByUploaderId(uploaderId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}