package com.skillswap.repository;

import com.skillswap.model.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("SELECT c FROM Course c WHERE c.creator.id = :creatorId ORDER BY c.createdAt DESC")
    List<Course> findAllByCreatorIdOrderByCreatedAtDesc(Long creatorId);

    @Query("SELECT c FROM Course c WHERE c.visibility = 'PUBLIC' ORDER BY c.createdAt DESC")
    List<Course> findAllPublicOrderByCreatedAtDesc();
}
