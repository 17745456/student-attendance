package com.example.attendance.service;

import com.example.attendance.entity.CourseSelection;

import java.util.List;

public interface CourseSelectionService {

    CourseSelection save(CourseSelection selection);

    void deleteById(Integer id);

    CourseSelection findById(Integer id);

    List<CourseSelection> findAll();

    List<CourseSelection> findByStudentId(String studentId);

    List<CourseSelection> findByCourseId(String courseId);

    long countByCourseId(String courseId);

    void cancelSelection(String studentId, String courseId);
}
