package com.example.attendance.service.impl;

import com.example.attendance.entity.Course;
import com.example.attendance.entity.CourseSelection;
import com.example.attendance.repository.CourseRepository;
import com.example.attendance.repository.CourseSelectionRepository;
import com.example.attendance.service.CourseService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseSelectionRepository courseSelectionRepository;

    @Override
    public Course save(Course course) {
        return courseRepository.save(course);
    }

    @Override
    public Course update(Course course) {
        return courseRepository.save(course);
    }

    @Override
    public void deleteById(String courseId) {
        courseRepository.deleteById(courseId);
    }

    @Override
    public Course findById(String courseId) {
        return courseRepository.findById(courseId).orElse(null);
    }

    @Override
    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    @Override
    public Page<Course> findAll(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }

    @Override
    public List<Course> findByTeacherId(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }

    @Override
    public List<Course> findByClassName(String className) {
        return courseRepository.findByClassName(className);
    }

    @Override
    public Page<Course> search(String keyword, String className, Long teacherId, Pageable pageable) {
        Specification<Course> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) {
                String pattern = "%" + keyword + "%";
                predicates.add(cb.or(
                    cb.like(root.get("courseName"), pattern),
                    cb.like(root.get("courseId"), pattern)
                ));
            }
            if (className != null && !className.isEmpty()) {
                predicates.add(cb.equal(root.get("className"), className));
            }
            if (teacherId != null) {
                predicates.add(cb.equal(root.get("teacherId"), teacherId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return courseRepository.findAll(spec, pageable);
    }

    @Override
    public List<Course> findByStudentId(String studentId) {
        List<CourseSelection> selections = courseSelectionRepository.findByStudentId(studentId);
        return selections.stream()
                .map(cs -> courseRepository.findById(cs.getCourseId()).orElse(null))
                .filter(c -> c != null)
                .collect(Collectors.toList());
    }

    @Override
    public LocalTime getCourseStartTime(String courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null || course.getStartTime() == null) {
            return LocalTime.of(8, 0);
        }
        return course.getStartTime();
    }
}
