package com.example.attendance.config;

import com.example.attendance.entity.*;
import com.example.attendance.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseSelectionRepository selectionRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        initUsers();
        initCourses();
    }

    private void initUsers() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setRealName("系统管理员");
        admin.setRole("ADMIN");
        admin.setStatus(1);
        userRepository.save(admin);

        User teacher1 = new User();
        teacher1.setUsername("teacher1");
        teacher1.setPassword(passwordEncoder.encode("123456"));
        teacher1.setRealName("张老师");
        teacher1.setRole("TEACHER");
        teacher1.setStatus(1);
        userRepository.save(teacher1);

        User teacher2 = new User();
        teacher2.setUsername("teacher2");
        teacher2.setPassword(passwordEncoder.encode("123456"));
        teacher2.setRealName("李老师");
        teacher2.setRole("TEACHER");
        teacher2.setStatus(1);
        userRepository.save(teacher2);
    }

    private void initCourses() {
        Course c1 = new Course();
        c1.setCourseId("CS101");
        c1.setCourseName("Java程序设计");
        c1.setClassName("计算机科学与技术1班");
        c1.setTeacherId(2L);
        c1.setClassroomName("A101");
        c1.setRows(8);
        c1.setCols(10);
        c1.setWeekday(1);
        c1.setStartWeek(1);
        c1.setEndWeek(16);
        c1.setStartTime(LocalTime.of(8, 0));
        courseRepository.save(c1);

        Course c2 = new Course();
        c2.setCourseId("CS102");
        c2.setCourseName("数据库原理");
        c2.setClassName("计算机科学与技术1班");
        c2.setTeacherId(3L);
        c2.setClassroomName("B201");
        c2.setRows(6);
        c2.setCols(8);
        c2.setWeekday(3);
        c2.setStartWeek(1);
        c2.setEndWeek(16);
        c2.setStartTime(LocalTime.of(9, 0));
        courseRepository.save(c2);

        Course c3 = new Course();
        c3.setCourseId("SE201");
        c3.setCourseName("软件工程");
        c3.setClassName("软件工程2班");
        c3.setTeacherId(2L);
        c3.setClassroomName("C301");
        c3.setRows(10);
        c3.setCols(12);
        c3.setWeekday(2);
        c3.setStartWeek(1);
        c3.setEndWeek(16);
        c3.setStartTime(LocalTime.of(8, 30));
        courseRepository.save(c3);
    }
}
