package com.skillswap.service;

import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.model.dto.request.CourseRequest;
import com.skillswap.model.dto.response.CourseDetailResponse;
import com.skillswap.model.dto.response.CourseLessonResponse;
import com.skillswap.model.dto.response.CourseResourceResponse;
import com.skillswap.model.dto.response.CourseSummaryResponse;
import com.skillswap.model.entity.Course;
import com.skillswap.model.entity.CourseLesson;
import com.skillswap.model.entity.CourseResource;
import com.skillswap.model.entity.User;
import com.skillswap.repository.CourseLessonRepository;
import com.skillswap.repository.CourseRepository;
import com.skillswap.repository.CourseResourceRepository;
import com.skillswap.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseLessonRepository courseLessonRepository;
    private final CourseResourceRepository courseResourceRepository;
    private final UserRepository userRepository;

    public List<CourseSummaryResponse> getMyCourses(Long currentUserId) {
        return courseRepository.findAllByCreatorIdOrderByCreatedAtDesc(currentUserId)
                .stream()
                .map(course -> CourseSummaryResponse.from(
                        course,
                        courseLessonRepository.countByCourseId(course.getId()),
                        courseResourceRepository.countByCourseId(course.getId())
                ))
                .collect(Collectors.toList());
    }

    public List<CourseSummaryResponse> getPublicCourses() {
        return courseRepository.findAllPublicOrderByCreatedAtDesc()
                .stream()
                .map(course -> CourseSummaryResponse.from(
                        course,
                        courseLessonRepository.countByCourseId(course.getId()),
                        courseResourceRepository.countByCourseId(course.getId())
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseSummaryResponse createCourse(CourseRequest.Create request, Long currentUserId) {
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Course course = Course.builder()
                .creator(creator)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .visibility("PUBLIC")
                .build();

        Course saved = courseRepository.save(course);
        return CourseSummaryResponse.from(saved, 0, 0);
    }

    @Transactional
    public CourseSummaryResponse updateCourse(Long courseId, CourseRequest.Update request, Long currentUserId) {
        Course course = getOwnedCourse(courseId, currentUserId);

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            course.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            course.setDescription(request.getDescription());
        }

        Course saved = courseRepository.save(course);
        return CourseSummaryResponse.from(
                saved,
                courseLessonRepository.countByCourseId(saved.getId()),
                courseResourceRepository.countByCourseId(saved.getId())
        );
    }

    @Transactional
    public void deleteCourse(Long courseId, Long currentUserId) throws IOException {
        Course course = getOwnedCourse(courseId, currentUserId);

        List<CourseLesson> lessons = courseLessonRepository.findByCourseIdOrderByPositionOrderAscCreatedAtAsc(courseId);
        for (CourseLesson lesson : lessons) {
            deletePhysicalFile(lesson.getVideoUrl());
        }

        List<CourseResource> resources = courseResourceRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
        for (CourseResource resource : resources) {
            deletePhysicalFile(resource.getFileUrl());
        }

        courseRepository.delete(course);
    }

    public CourseDetailResponse getCourseDetail(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        List<CourseLessonResponse> lessons = courseLessonRepository
                .findByCourseIdOrderByPositionOrderAscCreatedAtAsc(courseId)
                .stream()
                .map(CourseLessonResponse::from)
                .collect(Collectors.toList());

        List<CourseResourceResponse> resources = courseResourceRepository
                .findByCourseIdOrderByCreatedAtDesc(courseId)
                .stream()
                .map(CourseResourceResponse::from)
                .collect(Collectors.toList());

        return CourseDetailResponse.builder()
                .id(course.getId())
                .creatorId(course.getCreator().getId())
                .creatorName(course.getCreator().getName())
                .title(course.getTitle())
                .description(course.getDescription())
                .visibility(course.getVisibility())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .lessons(lessons)
                .resources(resources)
                .build();
    }

    @Transactional
    public CourseLessonResponse addLesson(Long courseId, String title, String description, Integer positionOrder, MultipartFile video, Long currentUserId) throws IOException {
        Course course = getOwnedCourse(courseId, currentUserId);

        if (video == null || video.isEmpty()) {
            throw new IllegalArgumentException("Video file is required");
        }
        if (!isSupportedVideo(video)) {
            throw new IllegalArgumentException("Only video files are allowed");
        }

        String safeTitle = (title == null || title.isBlank()) ? stripExtension(video.getOriginalFilename()) : title.trim();
        String videoUrl = saveFile(video, "uploads/courses/videos");

        CourseLesson lesson = CourseLesson.builder()
                .course(course)
                .title(safeTitle)
                .description(description)
                .videoName(video.getOriginalFilename())
                .videoUrl(videoUrl)
                .positionOrder(positionOrder)
                .build();

        return CourseLessonResponse.from(courseLessonRepository.save(lesson));
    }

    @Transactional
    public void deleteLesson(Long courseId, Long lessonId, Long currentUserId) throws IOException {
        Course course = getOwnedCourse(courseId, currentUserId);

        CourseLesson lesson = courseLessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        if (!lesson.getCourse().getId().equals(course.getId())) {
            throw new IllegalArgumentException("Lesson does not belong to this course");
        }

        deletePhysicalFile(lesson.getVideoUrl());
        courseLessonRepository.delete(lesson);
    }

    @Transactional
    public CourseResourceResponse uploadResource(Long courseId, String title, MultipartFile file, Long currentUserId) throws IOException {
        Course course = getOwnedCourse(courseId, currentUserId);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Resource file is required");
        }

        String fileUrl = saveFile(file, "uploads/courses/resources");
        CourseResource resource = CourseResource.builder()
                .course(course)
                .title((title == null || title.isBlank()) ? file.getOriginalFilename() : title.trim())
                .fileName(file.getOriginalFilename())
                .fileUrl(fileUrl)
                .fileType(file.getContentType())
                .fileSize(formatSize(file.getSize()))
                .build();

        return CourseResourceResponse.from(courseResourceRepository.save(resource));
    }

    @Transactional
    public void deleteResource(Long courseId, Long resourceId, Long currentUserId) throws IOException {
        Course course = getOwnedCourse(courseId, currentUserId);

        CourseResource resource = courseResourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        if (!resource.getCourse().getId().equals(course.getId())) {
            throw new IllegalArgumentException("Resource does not belong to this course");
        }

        deletePhysicalFile(resource.getFileUrl());
        courseResourceRepository.delete(resource);
    }

    private Course getOwnedCourse(Long courseId, Long currentUserId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (!course.getCreator().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only edit your own courses");
        }
        return course;
    }

    private String saveFile(MultipartFile file, String directory) throws IOException {
        Path uploadDir = Paths.get(directory);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        String extension = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            extension = original.substring(original.lastIndexOf('.'));
        }

        String savedName = UUID.randomUUID() + extension;
        Path filePath = uploadDir.resolve(savedName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        String normalizedDirectory = directory.replace('\\', '/');
        if (normalizedDirectory.startsWith("uploads/")) {
            normalizedDirectory = normalizedDirectory.substring("uploads/".length());
        }

        return "/uploads/" + normalizedDirectory + "/" + savedName;
    }

    private void deletePhysicalFile(String fileUrl) throws IOException {
        if (fileUrl == null || fileUrl.isBlank() || !fileUrl.startsWith("/uploads/")) {
            return;
        }

        Path filePath = Paths.get(fileUrl.substring(1));
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }
    }

    private String formatSize(long bytes) {
        if (bytes >= 1048576) {
            return String.format("%.1f MB", bytes / 1048576.0);
        }
        return String.format("%.0f KB", bytes / 1024.0);
    }

    private String stripExtension(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "Untitled Lesson";
        }
        int idx = fileName.lastIndexOf('.');
        if (idx <= 0) {
            return fileName;
        }
        return fileName.substring(0, idx);
    }

    private boolean isSupportedVideo(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null && contentType.toLowerCase(Locale.ENGLISH).startsWith("video/")) {
            return true;
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.contains(".")) {
            return false;
        }

        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ENGLISH);
        Set<String> allowed = Set.of("mp4", "mov", "m4v", "avi", "mkv", "webm");
        return allowed.contains(ext);
    }
}
