package com.example.attendance.controller;

import com.example.attendance.dto.ImportResult;
import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.Student;
import com.example.attendance.entity.User;
import com.example.attendance.repository.StudentRepository;
import com.example.attendance.repository.UserRepository;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.service.CourseService;
import com.example.attendance.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/checkIn")
    public String checkInPage(Model model) {
        String studentId = getCurrentStudentId();
        if (studentId == null) {
            model.addAttribute("error", "无法识别当前学生身份，请联系管理员");
            return "attendance/check-in";
        }
        model.addAttribute("courses", courseService.findByStudentId(studentId));
        model.addAttribute("now", LocalDateTime.now());
        model.addAttribute("title", "考勤打卡");
        return "attendance/check-in";
    }

    @PostMapping("/checkIn")
    public String checkIn(@RequestParam String courseId,
                          @RequestParam(required = false) String remark,
                          RedirectAttributes redirectAttributes) {
        String studentId = getCurrentStudentId();
        if (studentId == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "无法识别当前学生身份");
            return "redirect:/attendance/checkIn";
        }

        LocalTime classStartTime = courseService.getCourseStartTime(courseId);
        LocalDateTime now = LocalDateTime.now();
        LocalTime nowTime = now.toLocalTime();

        LocalTime windowStart = classStartTime.minusMinutes(15);
        LocalTime windowEnd = classStartTime.plusMinutes(30);
        if (nowTime.isBefore(windowStart) || nowTime.isAfter(windowEnd)) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "不在打卡时间范围内（课程开始前15分钟至开始后30分钟）");
            return "redirect:/attendance/checkIn";
        }

        Student student = studentService.findByStudentId(studentId).orElse(null);
        if (student == null) {
            redirectAttributes.addFlashAttribute("errorMsg", "学生信息不存在");
            return "redirect:/attendance/checkIn";
        }

        Attendance attendance = new Attendance();
        attendance.setStudentId(studentId);
        attendance.setStudentName(student.getName());
        attendance.setCourseId(courseId);
        attendance.setCheckInTime(now);
        attendance.setCreateTime(now);

        if (nowTime.isAfter(classStartTime)) {
            attendance.setStatus("LATE");
        } else {
            attendance.setStatus("NORMAL");
        }

        if (remark != null && !remark.isEmpty()) {
            attendance.setRemark(remark);
        }

        attendanceService.save(attendance);
        redirectAttributes.addFlashAttribute("successMsg", "打卡成功！时间：" + now);
        return "redirect:/attendance/list";
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String courseId,
                       @RequestParam(required = false) String studentId,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate,
                       @RequestParam(required = false) String quickFilter,
                       @RequestParam(defaultValue = "createTime") String sortField,
                       @RequestParam(defaultValue = "desc") String sortDirection,
                       Model model) {

        Sort sort = sortDirection.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;

        if (quickFilter != null && !quickFilter.isEmpty()) {
            LocalDate today = LocalDate.now();
            switch (quickFilter) {
                case "today":
                    startDateTime = today.atStartOfDay();
                    endDateTime = today.plusDays(1).atStartOfDay();
                    break;
                case "week":
                    LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                    startDateTime = weekStart.atStartOfDay();
                    endDateTime = weekStart.plusDays(7).atStartOfDay();
                    break;
                case "month":
                    LocalDate monthStart = today.withDayOfMonth(1);
                    startDateTime = monthStart.atStartOfDay();
                    endDateTime = monthStart.plusMonths(1).atStartOfDay();
                    break;
            }
        } else {
            if (startDate != null && !startDate.isEmpty()) {
                startDateTime = LocalDate.parse(startDate).atStartOfDay();
            }
            if (endDate != null && !endDate.isEmpty()) {
                endDateTime = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
            }
        }

        // 角色过滤
        User currentUser = getCurrentUser();
        List<String> filterStudentIds = null;

        if (currentUser != null && "TEACHER".equals(currentUser.getRole())) {
            List<Student> myStudents = studentRepository.findByTeacherId(currentUser.getId());
            filterStudentIds = myStudents.stream().map(Student::getStudentId).collect(Collectors.toList());
            if (filterStudentIds.isEmpty()) filterStudentIds = List.of("__none__");
        } else if (currentUser != null && "STUDENT".equals(currentUser.getRole())) {
            String myId = getCurrentStudentId();
            if (myId != null) filterStudentIds = List.of(myId);
            else filterStudentIds = List.of("__none__");
        }

        Page<Attendance> attendancePage;
        if (filterStudentIds != null) {
            attendancePage = attendanceService.searchByStudentIds(
                    courseId, filterStudentIds, status, startDateTime, endDateTime, pageable);
        } else {
            attendancePage = attendanceService.search(
                    courseId, studentId, status, startDateTime, endDateTime, pageable);
        }

        model.addAttribute("attendances", attendancePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", attendancePage.getTotalPages());
        model.addAttribute("totalElements", attendancePage.getTotalElements());
        model.addAttribute("courseId", courseId);
        model.addAttribute("studentId", studentId);
        model.addAttribute("status", status);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("quickFilter", quickFilter);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("title", "考勤记录");
        return "attendance/list";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("attendance", new Attendance());
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("title", "添加考勤");
        return "attendance/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Attendance attendance, RedirectAttributes redirectAttributes) {
        attendanceService.save(attendance);
        redirectAttributes.addFlashAttribute("successMsg", "考勤记录保存成功");
        return "redirect:/attendance/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        attendanceService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMsg", "考勤记录删除成功");
        return "redirect:/attendance/list";
    }

    @GetMapping("/import")
    public String importPage(Model model) {
        User currentUser = getCurrentUser();
        List<com.example.attendance.entity.Course> courses;
        if (currentUser != null && "TEACHER".equals(currentUser.getRole())) {
            courses = courseService.findByTeacherId(currentUser.getId());
        } else {
            courses = courseService.findAll();
        }
        model.addAttribute("courses", courses);
        model.addAttribute("title", "批量导入考勤");
        return "attendance/import";
    }

    @PostMapping("/import")
    public String importFile(@RequestParam("file") MultipartFile file,
                             @RequestParam("courseId") String courseId,
                             RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMsg", "请选择一个文件");
            return "redirect:/attendance/import";
        }

        if (courseId == null || courseId.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMsg", "请选择一个课程");
            return "redirect:/attendance/import";
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            redirectAttributes.addFlashAttribute("errorMsg", "仅支持 .xlsx 和 .xls 格式的Excel文件");
            return "redirect:/attendance/import";
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            redirectAttributes.addFlashAttribute("errorMsg", "文件大小不能超过10MB");
            return "redirect:/attendance/import";
        }

        try {
            User currentUser = getCurrentUser();
            Long teacherId = (currentUser != null && "TEACHER".equals(currentUser.getRole()))
                    ? currentUser.getId() : null;

            ImportResult result = attendanceService.importFromExcel(file.getInputStream(), courseId, teacherId);

            StringBuilder msg = new StringBuilder();
            msg.append("导入完成！成功 ").append(result.getSuccessCount()).append(" 条");
            if (result.getFailCount() > 0) {
                msg.append("，失败 ").append(result.getFailCount()).append(" 条");
            }
            redirectAttributes.addFlashAttribute("successMsg", msg.toString());

            if (!result.getErrors().isEmpty()) {
                redirectAttributes.addFlashAttribute("importErrors", result.getErrors());
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "导入失败：" + e.getMessage());
        }

        return "redirect:/attendance/import";
    }

    @GetMapping("/statistics")
    public String statistics(@RequestParam(required = false) String studentId,
                             @RequestParam(required = false) String courseId,
                             @RequestParam(required = false) String startDate,
                             @RequestParam(required = false) String endDate,
                             @RequestParam(required = false) String period,
                             Model model) {

        LocalDateTime startDateTime;
        LocalDateTime endDateTime;

        if (period != null && !period.isEmpty()) {
            LocalDate today = LocalDate.now();
            switch (period) {
                case "week":
                    LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                    startDateTime = weekStart.atStartOfDay();
                    endDateTime = weekStart.plusDays(7).atStartOfDay();
                    break;
                case "month":
                    LocalDate monthStart = today.withDayOfMonth(1);
                    startDateTime = monthStart.atStartOfDay();
                    endDateTime = monthStart.plusMonths(1).atStartOfDay();
                    break;
                case "semester":
                    startDateTime = today.withDayOfYear(1).atStartOfDay();
                    endDateTime = today.plusYears(1).withDayOfYear(1).atStartOfDay();
                    break;
                default:
                    startDateTime = today.atStartOfDay();
                    endDateTime = today.plusDays(1).atStartOfDay();
                    break;
            }
        } else {
            if (startDate != null && !startDate.isEmpty()) {
                startDateTime = LocalDate.parse(startDate).atStartOfDay();
            } else {
                startDateTime = LocalDate.now().withDayOfMonth(1).atStartOfDay();
            }
            if (endDate != null && !endDate.isEmpty()) {
                endDateTime = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
            } else {
                endDateTime = LocalDate.now().plusDays(1).atStartOfDay();
            }
        }

        // 学生统计：自动使用当前学生身份
        if (studentId == null || studentId.isEmpty()) {
            studentId = getCurrentStudentId();
        }
        Map<String, Object> studentStats = null;
        if (studentId != null && !studentId.isEmpty()) {
            studentStats = attendanceService.getStudentStatistics(studentId, startDateTime, endDateTime);
        }

        // 课程统计
        Map<String, Object> courseStats = null;
        if (courseId != null && !courseId.isEmpty()) {
            courseStats = attendanceService.getCourseStatistics(courseId, startDateTime, endDateTime);
        }

        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("courseId", courseId);
        model.addAttribute("studentId", studentId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("period", period);
        model.addAttribute("studentStats", studentStats);
        model.addAttribute("courseStats", courseStats);
        model.addAttribute("currentUser", getCurrentUser());
        model.addAttribute("title", "考勤统计");
        return "attendance/statistics";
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
