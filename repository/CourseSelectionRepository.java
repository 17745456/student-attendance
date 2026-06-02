package com.example.attendance.repository;

import com.example.attendance.entity.CourseSelection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseSelectionRepository extends JpaRepository<CourseSelection, Integer> {

    List<CourseSelection> findByStudentId(String studentId);

    List<CourseSelection> findByCourseId(String courseId);

    Optional<CourseSelection> findByStudentIdAndCourseId(String studentId, String courseId);

    long countByCourseId(String courseId);

    void deleteByStudentIdAndCourseId(String studentId, String courseId);
}
