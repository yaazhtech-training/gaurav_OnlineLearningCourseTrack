package com.example.Course.Repository;

import com.example.Course.Entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VideoRepository extends JpaRepository<Video, Long> {
    Video findByCourseIdAndSequenceNumber(Long id, int i);
    long countByCourseId(Long courseId);

    List<Video> findByCourseIdOrderBySequenceNumberAsc(Long courseId);
}
