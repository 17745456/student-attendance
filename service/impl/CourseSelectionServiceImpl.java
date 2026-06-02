package com.example.attendance.service.impl;

import com.example.attendance.entity.CourseSelection;
import com.example.attendance.repository.CourseSelectionRepository;
import com.example.attendance.service.CourseSelectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseSelectionServiceImpl implements CourseSelectionService {

    @Autowired
    private CourseSelectionRepository selectionRepository;

    @Override
    public CourseSelection save(CourseSelection selection) {
        return selectionRepository.save(selection);
    }

    @Override
    public void deleteById(Integer id) {
        selectionRepository.deleteById(id);
    }

    @Override
    public CourseSelection findById(Integer id) {
        return selectionRepository.findById(id).orElse(null);
    }

    @Override
    public List<CourseSelection> findAll() {
        return selectionRepository.findAll();
    }

    @Override
    public List<CourseSelection> findByStudentId(String studentId) {
        return selectionRepository.findByStudentId(studentId);
    }

    @Override
    public List<CourseSelection> findByCourseId(String courseId) {
        return selectionRepository.findByCourseId(courseId);
    }

    @Override
    public long countByCourseId(String courseId) {
        return selectionRepository.countByCourseId(courseId);
    }

    @Override
    @Transactional
    public void cancelSelection(String studentId, String courseId) {
        selectionRepository.deleteByStudentIdAndCourseId(studentId, courseId);
    }
}
