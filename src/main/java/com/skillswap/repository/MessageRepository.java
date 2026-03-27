package com.skillswap.repository;

import com.skillswap.model.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByMatchIdOrderBySentAtAsc(Long matchId);

    @Query("SELECT COUNT(m) FROM Message m WHERE m.match.id = :matchId AND m.sender.id != :userId AND m.isRead = false")
    long countUnreadMessages(Long matchId, Long userId);
}
