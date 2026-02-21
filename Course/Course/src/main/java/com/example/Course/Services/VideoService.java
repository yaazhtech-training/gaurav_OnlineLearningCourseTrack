package com.example.Course.Services;

import com.example.Course.Entity.UserVideoProgress;
import com.example.Course.Entity.Video;
import com.example.Course.Entity.VideoResponseDTO;
import com.example.Course.Repository.EnrollmentRepository;
import com.example.Course.Repository.UserVideoProgressRepository;
import com.example.Course.Repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VideoService {

    @Autowired
    private VideoRepository videoRepository;
    @Autowired
    private UserVideoProgressRepository progressRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    public boolean canAccessVideo(Long userId, Video video) {
        if(video.getSequenceNumber() == 1) {
            return true; // first video always accessible
        }
        Video previousVideo = videoRepository
                .findByCourseIdAndSequenceNumber(
                        video.getCourse().getId(),
                        video.getSequenceNumber() - 1);
        return progressRepository
                .existsByUserIdAndVideoIdAndCompletedTrue(
                        userId,
                        previousVideo.getId());
    }

    public List<VideoResponseDTO> getCourseVideos(Long courseId, Long userId) {
        if (!enrollmentRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new RuntimeException("User not enrolled");
        }
        List<Video> videos =
                videoRepository.findByCourseIdOrderBySequenceNumberAsc(courseId);
        List<VideoResponseDTO> response = new ArrayList<>();
        for (Video video : videos) {
            boolean completed = progressRepository
                    .existsByUserIdAndVideoIdAndCompletedTrue(userId, video.getId());
            boolean unlocked;
            if (video.getSequenceNumber() == 1) {
                unlocked = true;
            } else {
                Video previousVideo =
                        videoRepository.findByCourseIdAndSequenceNumber(
                                courseId,
                                video.getSequenceNumber() - 1);
                unlocked = progressRepository
                        .existsByUserIdAndVideoIdAndCompletedTrue(
                                userId,
                                previousVideo.getId());
            }
            response.add(new VideoResponseDTO(
                    video.getId(),
                    video.getTitle(),
                    video.getSequenceNumber(),
                    unlocked,
                    completed
            ));
        }
        return response;
    }

    public double completeVideo(Long userId, Long videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        if (!canAccessVideo(userId, video)) {
            throw new RuntimeException("Cannot complete locked video");
        }
        UserVideoProgress progress =
                progressRepository
                        .findByUserIdAndVideoId(userId, videoId)
                        .orElse(new UserVideoProgress());
        progress.setUserId(userId);
        progress.setVideoId(videoId);
        progress.setCompleted(true);
        progressRepository.save(progress);
        return getCourseProgress(userId, video.getCourse().getId()).size();
    }

    public Video getVideo(Long videoId, Long userId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        Long courseId = video.getCourse().getId();
        if (!enrollmentRepository.existsByUserIdAndCourseId(userId, courseId)) {
            throw new RuntimeException("User not enrolled");
        }
        if (!canAccessVideo(userId, video)) {
            throw new RuntimeException("Video locked");
        }
        return video;
    }

    public Map<String, Object> getCourseProgress(Long userId, Long courseId) {
        long totalVideos = videoRepository.countByCourseId(courseId);
        long completedVideos =
                progressRepository.countCompletedVideos(userId, courseId);
        double percentage = totalVideos == 0 ? 0 :
                ((double) completedVideos / totalVideos) * 100;
        Map<String, Object> result = new HashMap<>();
        result.put("totalVideos", totalVideos);
        result.put("completedVideos", completedVideos);
        result.put("progressPercentage", percentage);
        return result;
    }
}
