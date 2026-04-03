package com.skillswap.controller;

import com.skillswap.model.dto.response.ResourceResponse;
import com.skillswap.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    // GET /api/resources/match/{matchId}
    @GetMapping("/match/{matchId}")
    public ResponseEntity<List<ResourceResponse>> getByMatch(
            @PathVariable Long matchId
    ) {
        return ResponseEntity.ok(resourceService.getByMatchId(matchId));
    }

    // POST /api/resources/upload
    @PostMapping("/upload")
    public ResponseEntity<ResourceResponse> upload(
            @RequestParam("file")       MultipartFile file,
            @RequestParam("matchId")    Long matchId,
            @RequestParam("uploaderId") Long uploaderId
    ) throws IOException {
        return ResponseEntity.ok(
            resourceService.upload(file, matchId, uploaderId)
        );
    }

    // DELETE /api/resources/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            @PathVariable Long id
    ) throws IOException {
        resourceService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Deleted successfully"));
    }

    // ResourceController.java — បន្ថែម endpoint នេះ
    @GetMapping("/user/{uploaderId}")
    public ResponseEntity<List<ResourceResponse>> getByUploader(
            @PathVariable Long uploaderId
    ) {
        return ResponseEntity.ok(resourceService.getByUploaderId(uploaderId));
    }
}