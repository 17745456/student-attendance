package com.example.attendance.service;

import com.example.attendance.entity.Attendance;
import com.example.attendance.repository.AttendanceRepository;
import com.example.attendance.service.impl.AttendanceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    private Attendance sample;

    @BeforeEach
    void setUp() {
        sample = new Attendance();
        sample.setId(1);
        sample.setStudentId("2023001");
        sample.setStudentName("张三");
        sample.setCourseId("CS101");
        sample.setCheckInTime(LocalDateTime.now());
        sample.setStatus("NORMAL");
    }

    @Test
    void shouldSaveAttendance() {
        when(attendanceRepository.save(any())).thenReturn(sample);
        Attendance saved = attendanceService.save(sample);
        assertThat(saved).isNotNull();
        assertThat(saved.getStudentId()).isEqualTo("2023001");
    }

    @Test
    void shouldFindById() {
        when(attendanceRepository.findById(1)).thenReturn(Optional.of(sample));
        Attendance found = attendanceService.findById(1);
        assertThat(found).isNotNull();
        assertThat(found.getCourseId()).isEqualTo("CS101");
    }

    @Test
    void shouldReturnNullWhenNotFound() {
        when(attendanceRepository.findById(999)).thenReturn(Optional.empty());
        assertThat(attendanceService.findById(999)).isNull();
    }

    @Test
    void shouldDeleteById() {
        doNothing().when(attendanceRepository).deleteById(1);
        attendanceService.deleteById(1);
        verify(attendanceRepository, times(1)).deleteById(1);
    }

    @Test
    void checkInShouldDefaultStatus() {
        Attendance checkIn = new Attendance();
        checkIn.setStudentId("2023002");
        checkIn.setCourseId("CS102");

        when(attendanceRepository.save(any())).thenReturn(checkIn);

        Attendance result = attendanceService.checkIn(checkIn);
        assertThat(result.getCheckInTime()).isNotNull();
        assertThat(result.getStatus()).isEqualTo("NORMAL");
    }
}
