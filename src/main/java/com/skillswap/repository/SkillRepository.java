package com.skillswap.repository;

import com.skillswap.model.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByUserId(Long userId);
    List<Skill> findByUserIdAndType(Long userId, String type);
    List<Skill> findByType(String type);

    @Query("SELECT DISTINCT s.category FROM Skill s WHERE s.category IS NOT NULL")
    List<String> findAllCategories();

    @Query("SELECT s FROM Skill s WHERE LOWER(s.skillName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Skill> searchBySkillName(String keyword);
}
