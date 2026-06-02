package com.example.attendance.service;

import com.example.attendance.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalTime;
import java.util.List;

public interface CourseService {

    Course save(Course course);

    Course update(Course course);

    void deleteById(String courseId);

    Course findById(String courseId);

    List<Course> findAll();

    Page<Course> findAll(Pageable pageable);

    List<Course> findByTeacherId(Long teacherId);

    List<Course> findByClassName(String className);

    Page<Course> search(String keyword, String className, Long teacherId, Pageable pageable);

    List<Course> findByStudentId(String studentId);

    LocalTime getCourseStartTime(String courseId);
}
