package com.example.attendance.service.impl;

import com.example.attendance.entity.LeaveApplication;
import com.example.attendance.repository.LeaveApplicationRepository;
import com.example.attendance.service.LeaveApplicationService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class LeaveApplicationServiceImpl implements LeaveApplicationService {

    @Autowired
    private LeaveApplicationRepository leaveRepository;

    @Override
    public LeaveApplication apply(LeaveApplication application) {
        application.setStatus("PENDING");
        application.setApplyTime(LocalDateTime.now());
        return leaveRepository.save(application);
    }

    @Override
    public LeaveApplication approve(Long id, boolean approved, String remark) {
        LeaveApplication app = leaveRepository.findById(id).orElse(null);
        if (app == null) return null;

        app.setStatus(approved ? "APPROVED" : "REJECTED");
        app.setApprovalTime(LocalDateTime.now());
        app.setApproverRemark(remark);
        return leaveRepository.save(app);
    }

    @Override
    public void deleteById(Long id) {
        leaveRepository.deleteById(id);
    }

    @Override
    public LeaveApplication findById(Long id) {
        return leaveRepository.findById(id).orElse(null);
    }

    @Override
    public List<LeaveApplication> findAll() {
        return leaveRepository.findAll();
    }

    @Override
    public Page<LeaveApplication> findAll(Pageable pageable) {
        return leaveRepository.findAll(pageable);
    }

    @Override
    public List<LeaveApplication> findByStudentId(String studentId) {
        return leaveRepository.findByStudentId(studentId);
    }

    @Override
    public Page<LeaveApplication> findByStudentId(String studentId, Pageable pageable) {
        return leaveRepository.findByStudentId(studentId, pageable);
    }

    @Override
    public Page<LeaveApplication> search(String studentId, String status, Pageable pageable) {
        return searchByStudentIds(
                studentId != null && !studentId.isEmpty() ? List.of(studentId) : null,
                status, pageable);
    }

    @Override
    public Page<LeaveApplication> searchByStudentIds(Collection<String> studentIds, String status, Pageable pageable) {
        Specification<LeaveApplication> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (studentIds != null && !studentIds.isEmpty()) {
                predicates.add(root.get("studentId").in(studentIds));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return leaveRepository.findAll(spec, pageable);
    }

    @Override
    public long countByStatus(String status) {
        return leaveRepository.countByStatus(status);
    }
}
