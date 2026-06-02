package com.example.attendance.service;

import com.example.attendance.entity.LeaveApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;

public interface LeaveApplicationService {

    LeaveApplication apply(LeaveApplication application);

    LeaveApplication approve(Long id, boolean approved, String remark);

    void deleteById(Long id);

    LeaveApplication findById(Long id);

    List<LeaveApplication> findAll();

    Page<LeaveApplication> findAll(Pageable pageable);

    List<LeaveApplication> findByStudentId(String studentId);

    Page<LeaveApplication> findByStudentId(String studentId, Pageable pageable);

    Page<LeaveApplication> search(String studentId, String status, Pageable pageable);

    Page<LeaveApplication> searchByStudentIds(Collection<String> studentIds, String status, Pageable pageable);

    long countByStatus(String status);
}
