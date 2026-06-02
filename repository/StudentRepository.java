package com.example.attendance.repository;

import com.example.attendance.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {

    Optional<Student> findByStudentId(String studentId);

    List<Student> findByClassName(String className);

    Page<Student> findByClassName(String className, Pageable pageable);

    List<Student> findByNameContaining(String keyword);

    List<Student> findByNameContainingOrStudentIdContaining(String name, String studentId);

    Optional<Student> findByName(String name);

    long countByClassName(String className);

    boolean existsByStudentId(String studentId);

    List<Student> findByTeacherId(Long teacherId);

    Page<Student> findByTeacherId(Long teacherId, Pageable pageable);
}
