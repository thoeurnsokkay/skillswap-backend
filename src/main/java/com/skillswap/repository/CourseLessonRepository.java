package com.skillswap.repository;

import com.skillswap.model.entity.CourseLesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseLessonRepository extends JpaRepository<CourseLesson, Long> {
    List<CourseLesson> findByCourseIdOrderByPositionOrderAscCreatedAtAsc(Long courseId);
    long countByCourseId(Long courseId);
}
