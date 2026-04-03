package com.skillswap.controller;

import com.skillswap.model.dto.request.CourseRequest;
import com.skillswap.model.dto.response.*;
import com.skillswap.model.entity.User;
import com.skillswap.repository.UserRepository;
import com.skillswap.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;

    private Long getCurrentUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CourseSummaryResponse>>> getMyCourses(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok(courseService.getMyCourses(currentUserId)));
    }

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<List<CourseSummaryResponse>>> getPublicCourses() {
        return ResponseEntity.ok(ApiResponse.ok(courseService.getPublicCourses()));
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<ApiResponse<CourseDetailResponse>> getCourseDetail(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.ok(courseService.getCourseDetail(courseId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CourseSummaryResponse>> createCourse(
            @Valid @RequestBody CourseRequest.Create request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long currentUserId = getCurrentUserId(userDetails);
        CourseSummaryResponse created = courseService.createCourse(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Course created", created));
    }

    @PutMapping("/{courseId}")
    public ResponseEntity<ApiResponse<CourseSummaryResponse>> updateCourse(
            @PathVariable Long courseId,
            @Valid @RequestBody CourseRequest.Update request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.ok("Course updated", courseService.updateCourse(courseId, request, currentUserId)));
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {
        Long currentUserId = getCurrentUserId(userDetails);
        courseService.deleteCourse(courseId, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok("Course deleted", null));
    }

    @PostMapping("/{courseId}/lessons")
    public ResponseEntity<ApiResponse<CourseLessonResponse>> addLesson(
            @PathVariable Long courseId,
            @RequestParam("video") MultipartFile video,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "positionOrder", required = false) Integer positionOrder,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {
        Long currentUserId = getCurrentUserId(userDetails);
        CourseLessonResponse response = courseService.addLesson(courseId, title, description, positionOrder, video, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Lesson added", response));
    }

    @DeleteMapping("/{courseId}/lessons/{lessonId}")
    public ResponseEntity<ApiResponse<Void>> deleteLesson(
            @PathVariable Long courseId,
            @PathVariable Long lessonId,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {
        Long currentUserId = getCurrentUserId(userDetails);
        courseService.deleteLesson(courseId, lessonId, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok("Lesson deleted", null));
    }

    @PostMapping("/{courseId}/resources/upload")
    public ResponseEntity<ApiResponse<CourseResourceResponse>> uploadResource(
            @PathVariable Long courseId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {
        Long currentUserId = getCurrentUserId(userDetails);
        CourseResourceResponse response = courseService.uploadResource(courseId, title, file, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Resource uploaded", response));
    }

    @DeleteMapping("/{courseId}/resources/{resourceId}")
    public ResponseEntity<ApiResponse<Void>> deleteResource(
            @PathVariable Long courseId,
            @PathVariable Long resourceId,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {
        Long currentUserId = getCurrentUserId(userDetails);
        courseService.deleteResource(courseId, resourceId, currentUserId);
        return ResponseEntity.ok(ApiResponse.ok("Resource deleted", null));
    }
}
