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
@Table(name = "course_selection")
public class CourseSelection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "student_id", nullable = false, length = 20)
    private String studentId;

    @Column(name = "student_name", nullable = false, length = 50)
    private String studentName;

    @Column(name = "gender", length = 2)
    private String gender;

    @Column(name = "course_id", nullable = false, length = 20)
    private String courseId;

    @Column(name = "select_time")
    private LocalDateTime selectTime;

    @PrePersist
    protected void onCreate() {
        selectTime = LocalDateTime.now();
    }
}
