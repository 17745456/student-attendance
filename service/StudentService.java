package com.example.attendance.service;

import com.example.attendance.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface StudentService {

    Student save(Student student);

    Student update(Student student);

    void deleteById(Long id);

    Student findById(Long id);

    Optional<Student> findByStudentId(String studentId);

    Optional<Student> findByName(String name);

    List<Student> findAll();

    Page<Student> findAll(Pageable pageable);

    List<Student> findByClassName(String className);

    Page<Student> search(String keyword, String className, Integer status, Long teacherId, Pageable pageable);

    long countByClassName(String className);
}
