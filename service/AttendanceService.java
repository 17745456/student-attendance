package com.example.attendance.service;

import com.example.attendance.dto.ImportResult;
import com.example.attendance.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AttendanceService {

    Attendance save(Attendance attendance);

    Attendance checkIn(Attendance attendance);

    void deleteById(Integer id);

    Attendance findById(Integer id);

    List<Attendance> findAll();

    Page<Attendance> findAll(Pageable pageable);

    List<Attendance> findByCourseId(String courseId);

    List<Attendance> findByStudentId(String studentId);

    Page<Attendance> search(String courseId, String studentId, String status,
                           LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    Page<Attendance> searchByStudentIds(String courseId, List<String> studentIds, String status,
                                        LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    long countByCourseIdAndStatus(String courseId, String status);

    ImportResult importFromExcel(InputStream inputStream, String courseId, Long teacherId);

    Map<String, Object> getStudentStatistics(String studentId, LocalDateTime start, LocalDateTime end);

    Map<String, Object> getCourseStatistics(String courseId, LocalDateTime start, LocalDateTime end);
}
