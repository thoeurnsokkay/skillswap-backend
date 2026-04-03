package com.skillswap.repository;

import com.skillswap.model.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findByMatchId(Long matchId);
    // ResourceRepository.java — បន្ថែម method នេះ
    List<Resource> findByUploaderId(Long uploaderId);
}