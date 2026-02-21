package com.example.Course.Services;

import com.example.Course.Entity.Course;
import com.example.Course.Entity.Enrollment;
import com.example.Course.Repository.CourseRepository;
import com.example.Course.Repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    public String enroll(Long userId, Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new RuntimeException("Course not found");
        }
        if (enrollmentRepository.existsByUserIdAndCourseId(userId, courseId)) {
            return "User already enrolled";
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setUserId(userId);
        enrollment.setCourseId(courseId);
        enrollmentRepository.save(enrollment);
        return "Enrolled Successfully";
    }

    public List<Course> getUserCourses(Long userId) {
        List<Enrollment> enrollments = enrollmentRepository.findByUserId(userId);
        List<Long> courseIds = enrollments.stream()
                .map(Enrollment::getCourseId)
                .toList();
        return courseRepository.findAllById(courseIds);
    }

}