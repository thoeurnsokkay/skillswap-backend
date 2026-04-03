package com.skillswap.repository;

import com.skillswap.model.entity.CourseResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseResourceRepository extends JpaRepository<CourseResource, Long> {
    List<CourseResource> findByCourseIdOrderByCreatedAtDesc(Long courseId);
    long countByCourseId(Long courseId);
}
