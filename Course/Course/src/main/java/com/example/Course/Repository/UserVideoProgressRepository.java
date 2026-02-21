package com.example.Course.Repository;

import com.example.Course.Entity.UserVideoProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;


public interface UserVideoProgressRepository
        extends JpaRepository<UserVideoProgress, Long> {

    boolean existsByUserIdAndVideoIdAndCompletedTrue(Long userId, Long videoId);

    Optional<UserVideoProgress> findByUserIdAndVideoId(Long userId, Long videoId);

    @Query("""
        SELECT COUNT(p)
        FROM UserVideoProgress p
        JOIN Video v ON p.videoId = v.id
        WHERE p.userId = :userId
        AND v.course.id = :courseId
        AND p.completed = true
    """)
    long countCompletedVideos(Long userId, Long courseId);
}