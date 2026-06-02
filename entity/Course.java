package com.example.attendance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "course")
public class Course {

    @Id
    @Column(name = "course_id", length = 20)
    private String courseId;

    @Column(name = "course_name", nullable = false, length = 100)
    private String courseName;

    @Column(name = "class_name", nullable = false, length = 50)
    private String className;

    @Column(name = "teacher_id")
    private Long teacherId;

    @Column(name = "classroom_name", length = 50)
    private String classroomName;

    @Column(name = "seat_rows")
    private Integer rows;

    @Column(name = "seat_cols")
    private Integer cols;

    @Column(name = "exclude_seats", length = 200)
    private String excludeSeats;

    @Column(name = "weekday")
    private Integer weekday;

    @Column(name = "start_week")
    private Integer startWeek;

    @Column(name = "end_week")
    private Integer endWeek;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
