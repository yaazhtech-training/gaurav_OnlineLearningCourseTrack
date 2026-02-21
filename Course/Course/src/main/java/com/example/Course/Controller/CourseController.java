package com.example.Course.Controller;

import com.example.Course.Entity.Course;
import com.example.Course.Entity.Video;
import com.example.Course.Entity.VideoResponseDTO;
import com.example.Course.Services.CourseService;
import com.example.Course.Services.EnrollmentService;
import com.example.Course.Services.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("course")
public class CourseController {

    @Autowired
    private CourseService courseService;
    @Autowired
    private EnrollmentService enrollmentService;
    @Autowired
    private VideoService videoService;


    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Course> createCourse(
            @RequestPart("title") String title,
            @RequestPart("description") String description,
            @RequestPart("videos") List<MultipartFile> videos) throws IOException {

        Course savedCourse = courseService.createCourse(title, description, videos);

        return ResponseEntity.ok(savedCourse);
    }

    @GetMapping
    public List<Course> getAll(){
        return courseService.getAll();
    }

    @GetMapping("{courseId}")
    public Optional<Course> getById(@PathVariable Long courseId){
        return courseRepository.findById(courseId);
    }

    @PostMapping("/{courseId}/enroll/{userId}")
    public ResponseEntity<String> enroll(
            @PathVariable Long courseId,
            @PathVariable Long userId) {

        return ResponseEntity.ok(enrollmentService.enroll(userId, courseId));
    }
    @GetMapping("/{courseId}/progress")
    public ResponseEntity<Map<String, Object>> getProgress(
            @PathVariable Long courseId,
            @RequestParam Long userId) {

        return ResponseEntity.ok(
                videoService.getCourseProgress(userId, courseId)
        );
    }
    @GetMapping("/{courseId}/videos")
    public ResponseEntity<List<VideoResponseDTO>> getCourseVideos(
            @PathVariable Long courseId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(
                videoService.getCourseVideos(courseId, userId)
        );
    }
}

