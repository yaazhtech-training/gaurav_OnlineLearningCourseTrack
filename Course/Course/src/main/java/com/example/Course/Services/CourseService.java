package com.example.Course.Services;

import com.example.Course.Entity.Course;
import com.example.Course.Entity.Video;
import com.example.Course.Repository.CourseRepository;
import com.example.Course.Repository.UserVideoProgressRepository;
import com.example.Course.Repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class CourseService {

    @Autowired
    private VideoRepository videoRepository;
    @Autowired
    private UserVideoProgressRepository progressRepository;
    @Autowired
    private CourseRepository courseRepository;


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

    public Course createCourse(String title,
                               String description,
                               List<MultipartFile> videoFiles) throws IOException {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        List<Video> videoList = new ArrayList<>();
        int sequence = 1;
        for (MultipartFile file : videoFiles) {
            Video video = new Video();
            video.setTitle(file.getOriginalFilename());
            video.setVideo(file.getBytes());
            video.setSequenceNumber(sequence++);
            video.setCourse(course);
            videoList.add(video);
        }
        course.setVideos(videoList);
        return courseRepository.save(course);
    }

    public List<Course> getAll() {
        return courseRepository.findAll();
    }
    @GetMapping("{courseId}")
    public Optional<Course> getById(@PathVariable Long courseId){
        return courseRepository.findById(courseId);
    }
}
