package com.example.attendance.repository;

import com.example.attendance.entity.LeaveApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long>,
        JpaSpecificationExecutor<LeaveApplication> {

    List<LeaveApplication> findByStudentId(String studentId);

    Page<LeaveApplication> findByStudentId(String studentId, Pageable pageable);

    List<LeaveApplication> findByStatus(String status);

    Page<LeaveApplication> findByStatus(String status, Pageable pageable);

    long countByStudentIdAndStatus(String studentId, String status);

    long countByStatus(String status);
}
