package com.example.Course.Controller;

import com.example.Course.Entity.Course;
import com.example.Course.Entity.User;
import com.example.Course.Services.EnrollmentService;
import com.example.Course.Services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/createUser")
    public User createUser(@RequestBody User user){
        return userService.createUser(user);
    }

    @Autowired
    private EnrollmentService enrollmentService;

    @GetMapping("/{userId}/courses")
    public ResponseEntity<List<Course>> getUserCourses(@PathVariable Long userId) {
        return ResponseEntity.ok(
                enrollmentService.getUserCourses(userId)
        );
    }
}
