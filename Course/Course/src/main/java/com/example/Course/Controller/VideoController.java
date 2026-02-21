package com.example.Course.Controller;


import com.example.Course.Entity.Video;
import com.example.Course.Services.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("videos")
public class VideoController {

    @Autowired
    private VideoService videoService;

    @GetMapping("{videoId}")
    public ResponseEntity<Video> getVideo(
            @PathVariable Long videoId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(
                videoService.getVideo(videoId, userId)
        );
    }

    @PostMapping("{videoId}/complete")
    public ResponseEntity<Map<String, Object>> completeVideo(
            @PathVariable Long videoId,
            @RequestParam Long userId) {

        double progress = videoService.completeVideo(userId, videoId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Video completed");
        response.put("courseProgress", progress);

        return ResponseEntity.ok(response);
    }

}
