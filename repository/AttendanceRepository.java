package com.example.attendance.repository;

import com.example.attendance.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Integer>, JpaSpecificationExecutor<Attendance> {

    List<Attendance> findByCourseId(String courseId);

    List<Attendance> findByStudentId(String studentId);

    Optional<Attendance> findByStudentIdAndCourseIdAndCheckInTimeBetween(
            String studentId, String courseId, LocalDateTime start, LocalDateTime end);

    long countByCourseIdAndStatus(String courseId, String status);

    Page<Attendance> findByCourseId(String courseId, Pageable pageable);

    Page<Attendance> findByStudentId(String studentId, Pageable pageable);

    // 统计查询
    long countByStudentId(String studentId);

    long countByStudentIdAndStatus(String studentId, String status);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.studentId = :studentId AND a.checkInTime BETWEEN :start AND :end")
    long countByStudentIdAndDateRange(@Param("studentId") String studentId,
                                      @Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    @Query("SELECT a.status, COUNT(a) FROM Attendance a " +
           "WHERE a.studentId = :studentId AND a.checkInTime BETWEEN :start AND :end " +
           "GROUP BY a.status")
    List<Object[]> countGroupByStatus(@Param("studentId") String studentId,
                                      @Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    long countByCourseId(String courseId);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.courseId = :courseId AND a.checkInTime BETWEEN :start AND :end")
    long countByCourseIdAndDateRange(@Param("courseId") String courseId,
                                     @Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.courseId = :courseId AND a.status = :status AND a.checkInTime BETWEEN :start AND :end")
    long countByCourseIdAndStatusAndDateRange(@Param("courseId") String courseId,
                                              @Param("status") String status,
                                              @Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);
}
