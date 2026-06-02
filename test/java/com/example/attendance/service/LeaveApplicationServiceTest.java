package com.example.attendance.service;

import com.example.attendance.entity.LeaveApplication;
import com.example.attendance.repository.LeaveApplicationRepository;
import com.example.attendance.service.impl.LeaveApplicationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveApplicationServiceTest {

    @Mock
    private LeaveApplicationRepository leaveRepository;

    @InjectMocks
    private LeaveApplicationServiceImpl leaveService;

    @Test
    void applyShouldSetPendingStatus() {
        LeaveApplication app = new LeaveApplication();
        app.setStudentId("2023001");
        app.setReason("身体不适");

        when(leaveRepository.save(any())).thenReturn(app);

        LeaveApplication result = leaveService.apply(app);
        assertThat(result.getStatus()).isEqualTo("PENDING");
    }

    @Test
    void approveShouldSetApproved() {
        LeaveApplication app = new LeaveApplication();
        app.setId(1L);
        app.setStatus("PENDING");

        when(leaveRepository.findById(1L)).thenReturn(Optional.of(app));
        when(leaveRepository.save(any())).thenReturn(app);

        LeaveApplication result = leaveService.approve(1L, true, "同意");
        assertThat(result.getStatus()).isEqualTo("APPROVED");
        assertThat(result.getApproverRemark()).isEqualTo("同意");
    }

    @Test
    void approveShouldSetRejected() {
        LeaveApplication app = new LeaveApplication();
        app.setId(2L);
        app.setStatus("PENDING");

        when(leaveRepository.findById(2L)).thenReturn(Optional.of(app));
        when(leaveRepository.save(any())).thenReturn(app);

        LeaveApplication result = leaveService.approve(2L, false, "不符合请假条件");
        assertThat(result.getStatus()).isEqualTo("REJECTED");
    }

    @Test
    void findByIdShouldReturnNullWhenNotFound() {
        when(leaveRepository.findById(999L)).thenReturn(Optional.empty());
        assertThat(leaveService.findById(999L)).isNull();
    }
}
