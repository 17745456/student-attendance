package com.example.attendance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "leave_application")
public class LeaveApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false, length = 20)
    private String studentId;

    @Column(name = "student_name", length = 50)
    private String studentName;

    @Column(name = "course_id", length = 20)
    private String courseId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "status", length = 20)
    private String status;  // PENDING 待审批 / APPROVED 已批准 / REJECTED 已拒绝

    @Column(name = "apply_time")
    private LocalDateTime applyTime;

    @Column(name = "approval_time")
    private LocalDateTime approvalTime;

    @Column(name = "approver_remark", length = 255)
    private String approverRemark;

    @PrePersist
    protected void onCreate() {
        applyTime = LocalDateTime.now();
        if (status == null) status = "PENDING";
    }
}
