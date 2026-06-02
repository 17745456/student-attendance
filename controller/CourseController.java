package com.example.attendance.controller;

import com.example.attendance.entity.Course;
import com.example.attendance.entity.User;
import com.example.attendance.repository.UserRepository;
import com.example.attendance.service.CourseService;
import com.example.attendance.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String className,
                       @RequestParam(defaultValue = "courseId") String sortField,
                       @RequestParam(defaultValue = "asc") String sortDirection,
                       Model model) {

        Sort sort = sortDirection.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        User currentUser = getCurrentUser();
        Long teacherId = null;
        if (currentUser != null && "TEACHER".equals(currentUser.getRole())) {
            teacherId = currentUser.getId();
        }

        Page<Course> coursePage = courseService.search(keyword, className, teacherId, pageable);

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", coursePage.getTotalPages());
        model.addAttribute("totalElements", coursePage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("className", className);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("teachers", userService.findByRole("TEACHER"));
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("title", "课程管理");
        return "course/list";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("teachers", userService.findByRole("TEACHER"));
        model.addAttribute("title", "添加课程");
        return "course/form";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable String id, Model model) {
        Course course = courseService.findById(id);
        if (course == null) {
            return "redirect:/course/list";
        }
        model.addAttribute("course", course);
        model.addAttribute("teachers", userService.findByRole("TEACHER"));
        model.addAttribute("title", "编辑课程");
        return "course/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Course course, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser != null && "TEACHER".equals(currentUser.getRole())) {
            course.setTeacherId(currentUser.getId());
        }
        courseService.save(course);
        redirectAttributes.addFlashAttribute("successMsg", "保存成功");
        return "redirect:/course/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable String id, RedirectAttributes redirectAttributes) {
        courseService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMsg", "删除成功");
        return "redirect:/course/list";
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElse(null);
    }
}
