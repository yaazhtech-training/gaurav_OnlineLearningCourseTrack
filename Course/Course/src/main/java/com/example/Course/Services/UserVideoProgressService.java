package com.example.Course.Services;

import com.example.Course.Entity.UserVideoProgress;
import com.example.Course.Repository.UserVideoProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserVideoProgressService {

    @Autowired
    private UserVideoProgressRepository progressRepository;

    public void completeVideo(Long userId, Long videoId) {
        UserVideoProgress progress =
                progressRepository
                        .findByUserIdAndVideoId(userId, videoId)
                        .orElse(new UserVideoProgress());
        progress.setUserId(userId);
        progress.setVideoId(videoId);
        progress.setCompleted(true);
        progressRepository.save(progress);
    }
}