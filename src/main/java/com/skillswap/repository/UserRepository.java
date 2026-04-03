package com.skillswap.repository;

import com.skillswap.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query(value = """
            SELECT EXTRACT(YEAR FROM u.created_at) AS year,
                   EXTRACT(MONTH FROM u.created_at) AS month,
                   COUNT(*) AS total
            FROM users u
            WHERE u.created_at >= :fromDate
            GROUP BY EXTRACT(YEAR FROM u.created_at), EXTRACT(MONTH FROM u.created_at)
            ORDER BY EXTRACT(YEAR FROM u.created_at), EXTRACT(MONTH FROM u.created_at)
            """, nativeQuery = true)
    List<MonthlySignupCount> countUserRegistrationsByMonth(@Param("fromDate") LocalDateTime fromDate);

    interface MonthlySignupCount {
        Integer getYear();
        Integer getMonth();
        Long getTotal();
    }
}
