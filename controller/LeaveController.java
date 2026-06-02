package com.example.attendance.controller;

import com.example.attendance.entity.LeaveApplication;
import com.example.attendance.entity.Student;
import com.example.attendance.entity.User;
import com.example.attendance.repository.StudentRepository;
import com.example.attendance.repository.UserRepository;
import com.example.attendance.service.CourseService;
import com.example.attendance.service.LeaveApplicationService;
import com.example.attendance.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/leave")
public class LeaveController {

    @Autowired
    private LeaveApplicationService leaveService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/apply")
    public String applyPage(Model model) {
        String studentId = getCurrentStudentId();
        if (studentId == null) {
            model.addAttribute("error", "无法识别当前学生身份");
            return "leave/apply";
        }
        model.addAttribute("courses", courseService.findByStudentId(studentId));
        model.addAttribute("studentId", studentId);
        model.addAttribute("title", "请假申请");
        return "leave/apply";
    }

    @PostMapping("/apply")
    public String apply(@RequestParam String courseId,
                        @RequestParam String startTime,
                        @RequestParam String endTime,
                        @RequestParam String reason,
                        RedirectAttributes redirectAttributes) {
        String studentId = getCurrentStudentId();
        if (studentId == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "无法识别当前学生身份");
            return "redirect:/leave/apply";
        }

        Student student = studentService.findByStudentId(studentId).orElse(null);
        if (student == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "学生信息不存在");
            return "redirect:/leave/apply";
        }

        try {
            LeaveApplication app = new LeaveApplication();
            app.setStudentId(studentId);
            app.setStudentName(student.getName());
            app.setCourseId(courseId.isEmpty() ? null : courseId);
            app.setStartTime(LocalDateTime.parse(startTime));
            app.setEndTime(LocalDateTime.parse(endTime));
            app.setReason(reason);

            leaveService.apply(app);
            redirectAttributes.addFlashAttribute("successMsg", "请假申请已提交，请等待审批");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "请假申请失败：" + e.getMessage());
        }

        return "redirect:/leave/list";
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String status,
                       Model model) {
        Sort sort = Sort.by("applyTime").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        User currentUser = getCurrentUser();
        Page<LeaveApplication> leavePage;

        if (currentUser != null && "STUDENT".equals(currentUser.getRole())) {
            String studentId = getCurrentStudentId();
            if (studentId != null) {
                leavePage = leaveService.search(studentId, status, pageable);
            } else {
                leavePage = Page.empty(pageable);
            }
            model.addAttribute("studentId", studentId);
        } else if (currentUser != null && "TEACHER".equals(currentUser.getRole())) {
            leavePage = searchByTeacherStudents(currentUser.getId(), status, pageable);
        } else {
            leavePage = leaveService.search(null, status, pageable);
        }

        model.addAttribute("leaves", leavePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", leavePage.getTotalPages());
        model.addAttribute("totalElements", leavePage.getTotalElements());
        model.addAttribute("status", status);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("title", "请假记录");
        return "leave/list";
    }

    @GetMapping("/manage")
    public String manage(@RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(required = false) String status,
                         Model model) {
        Sort sort = Sort.by("applyTime").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        User currentUser = getCurrentUser();
        Page<LeaveApplication> leavePage;

        if (currentUser != null && "TEACHER".equals(currentUser.getRole())) {
            leavePage = searchByTeacherStudents(currentUser.getId(), status, pageable);
        } else {
            leavePage = leaveService.search(null, status, pageable);
        }

        model.addAttribute("leaves", leavePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", leavePage.getTotalPages());
        model.addAttribute("totalElements", leavePage.getTotalElements());
        model.addAttribute("status", status);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("title", "请假审批");
        return "leave/manage";
    }

    @PostMapping("/approve/{id}")
    public String approve(@PathVariable Long id,
                          @RequestParam boolean approved,
                          @RequestParam(required = false) String remark,
                          RedirectAttributes redirectAttributes) {
        LeaveApplication app = leaveService.approve(id, approved, remark);
        if (app == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "请假申请不存在");
        } else {
            redirectAttributes.addFlashAttribute("successMsg",
                    approved ? "已批准该请假申请" : "已拒绝该请假申请");
        }
        return "redirect:/leave/manage";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        leaveService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMsg", "请假记录已删除");
        return "redirect:/leave/list";
    }

    private Page<LeaveApplication> searchByTeacherStudents(Long teacherId, String status, Pageable pageable) {
        List<Student> myStudents = studentRepository.findByTeacherId(teacherId);
        List<String> studentIds = myStudents.stream().map(Student::getStudentId).collect(Collectors.toList());
        if (studentIds.isEmpty()) {
            return Page.empty(pageable);
        }
        return leaveService.searchByStudentIds(studentIds, status, pageable);
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElse(null);
    }

    private String getCurrentStudentId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        String username = auth.getName();

        Optional<Student> byStudentId = studentService.findByStudentId(username);
        if (byStudentId.isPresent()) return byStudentId.get().getStudentId();

        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null && user.getRealName() != null) {
            Optional<Student> byName = studentService.findByName(user.getRealName());
            if (byName.isPresent()) return byName.get().getStudentId();
        }

        return null;
    }
}
