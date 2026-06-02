package com.example.attendance.controller;

import com.example.attendance.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private UserService userService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("title", "仪表盘");
        model.addAttribute("username", authentication.getName());
        model.addAttribute("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toList()));

        model.addAttribute("studentCount", studentService.findAll().size());
        model.addAttribute("courseCount", courseService.findAll().size());
        model.addAttribute("attendanceCount", attendanceService.findAll().size());
        model.addAttribute("teacherCount", userService.countByRole("TEACHER"));
        model.addAttribute("adminCount", userService.countByRole("ADMIN"));

        return "dashboard";
    }
}
