package com.example.attendance.service.impl;

import com.example.attendance.dto.ImportResult;
import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.Course;
import com.example.attendance.entity.Student;
import com.example.attendance.repository.AttendanceRepository;
import com.example.attendance.repository.CourseRepository;
import com.example.attendance.repository.StudentRepository;
import com.example.attendance.service.AttendanceService;
import jakarta.persistence.criteria.Predicate;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public Attendance save(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    @Override
    public Attendance checkIn(Attendance attendance) {
        attendance.setCheckInTime(LocalDateTime.now());
        if (attendance.getStatus() == null) {
            attendance.setStatus("NORMAL");
        }
        return attendanceRepository.save(attendance);
    }

    @Override
    public void deleteById(Integer id) {
        attendanceRepository.deleteById(id);
    }

    @Override
    public Attendance findById(Integer id) {
        return attendanceRepository.findById(id).orElse(null);
    }

    @Override
    public List<Attendance> findAll() {
        return attendanceRepository.findAll();
    }

    @Override
    public Page<Attendance> findAll(Pageable pageable) {
        return attendanceRepository.findAll(pageable);
    }

    @Override
    public List<Attendance> findByCourseId(String courseId) {
        return attendanceRepository.findByCourseId(courseId);
    }

    @Override
    public List<Attendance> findByStudentId(String studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    @Override
    public Page<Attendance> search(String courseId, String studentId, String status,
                                   LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return searchByStudentIds(courseId,
                studentId != null && !studentId.isEmpty() ? List.of(studentId) : null,
                status, startTime, endTime, pageable);
    }

    @Override
    public Page<Attendance> searchByStudentIds(String courseId, List<String> studentIds, String status,
                                               LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        Specification<Attendance> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (courseId != null && !courseId.isEmpty()) {
                predicates.add(cb.equal(root.get("courseId"), courseId));
            }
            if (studentIds != null && !studentIds.isEmpty()) {
                predicates.add(root.get("studentId").in(studentIds));
            }
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (startTime != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("checkInTime"), startTime));
            }
            if (endTime != null) {
                predicates.add(cb.lessThan(root.get("checkInTime"), endTime));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return attendanceRepository.findAll(spec, pageable);
    }

    @Override
    public long countByCourseIdAndStatus(String courseId, String status) {
        return attendanceRepository.countByCourseIdAndStatus(courseId, status);
    }

    @Override
    public ImportResult importFromExcel(InputStream inputStream, String courseId, Long teacherId) {
        ImportResult result = new ImportResult();

        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) {
            result.addError("课程编号 " + courseId + " 不存在");
            return result;
        }

        try (Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet.getLastRowNum() < 1) {
                result.addError("Excel文件为空，请检查文件内容");
                return result;
            }

            LocalDateTime now = LocalDateTime.now();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                if (isRowEmpty(row)) continue;

                try {
                    // 学生名单列：A-学号, B-姓名, C-性别, D-学院, E-年级, F-专业, G-班级
                    String studentId = getCellStringValue(row.getCell(0));
                    String name = getCellStringValue(row.getCell(1));
                    String gender = getCellStringValue(row.getCell(2));
                    // col 3: 学院, col 4: 年级, col 5: 专业 — 暂不存储，保留扩展
                    String className = getCellStringValue(row.getCell(6));

                    if (studentId.isEmpty()) {
                        result.incrementFail();
                        result.addError("第" + (i + 1) + "行：学号不能为空");
                        continue;
                    }

                    // 查找或创建学生
                    Student student = studentRepository.findByStudentId(studentId).orElse(null);
                    if (student == null) {
                        student = new Student();
                        student.setStudentId(studentId);
                        student.setStatus(1);
                    }
                    // 绑定到导入教师的门下
                    if (teacherId != null) {
                        student.setTeacherId(teacherId);
                    }

                    // 同步学生信息（用Excel中的最新数据更新）
                    if (name != null && !name.isEmpty()) {
                        student.setName(name);
                    } else if (student.getName() == null) {
                        student.setName(studentId);
                    }
                    if (gender != null && !gender.isEmpty()) {
                        student.setGender(gender);
                    }
                    if (className != null && !className.isEmpty()) {
                        student.setClassName(className);
                    }
                    studentRepository.save(student);

                    // 检查是否已存在该学生+课程的考勤记录
                    boolean alreadyExists = attendanceRepository
                            .findByStudentIdAndCourseIdAndCheckInTimeBetween(
                                    studentId, courseId,
                                    now.toLocalDate().atStartOfDay(),
                                    now.toLocalDate().plusDays(1).atStartOfDay())
                            .isPresent();

                    if (alreadyExists) {
                        result.incrementSuccess(); // 已存在也算成功
                        continue;
                    }

                    // 创建考勤记录
                    Attendance attendance = new Attendance();
                    attendance.setStudentId(studentId);
                    attendance.setStudentName(student.getName());
                    attendance.setCourseId(courseId);
                    attendance.setCheckInTime(now);
                    attendance.setStatus("NORMAL");
                    attendance.setCreateTime(now);

                    attendanceRepository.save(attendance);
                    result.incrementSuccess();

                } catch (Exception e) {
                    result.incrementFail();
                    result.addError("第" + (i + 1) + "行：处理失败 - " + e.getMessage());
                }
            }

        } catch (Exception e) {
            result.addError("解析Excel文件失败：" + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getStudentStatistics(String studentId, LocalDateTime start, LocalDateTime end) {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 使用 GROUP BY 查询，一次获取所有状态计数
        List<Object[]> statusCounts = attendanceRepository.countGroupByStatus(studentId, start, end);
        long total = 0, normal = 0, late = 0, early = 0, absent = 0;
        for (Object[] row : statusCounts) {
            String status = (String) row[0];
            long count = (Long) row[1];
            total += count;
            switch (status) {
                case "NORMAL" -> normal = count;
                case "LATE" -> late = count;
                case "EARLY" -> early = count;
                case "ABSENT" -> absent = count;
            }
        }

        stats.put("total", total);
        stats.put("normal", normal);
        stats.put("late", late);
        stats.put("early", early);
        stats.put("absent", absent);
        stats.put("rate", total > 0 ? Math.round(normal * 10000.0 / total) / 100.0 : 0);
        return stats;
    }

    @Override
    public Map<String, Object> getCourseStatistics(String courseId, LocalDateTime start, LocalDateTime end) {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 分别按日期范围查询各状态数量，保证一致性
        long total = attendanceRepository.countByCourseIdAndDateRange(courseId, start, end);
        long normal = attendanceRepository.countByCourseIdAndStatusAndDateRange(courseId, "NORMAL", start, end);
        long late = attendanceRepository.countByCourseIdAndStatusAndDateRange(courseId, "LATE", start, end);
        long early = attendanceRepository.countByCourseIdAndStatusAndDateRange(courseId, "EARLY", start, end);
        long absent = attendanceRepository.countByCourseIdAndStatusAndDateRange(courseId, "ABSENT", start, end);

        stats.put("total", total);
        stats.put("normal", normal);
        stats.put("late", late);
        stats.put("early", early);
        stats.put("absent", absent);
        stats.put("rate", total > 0 ? Math.round(normal * 10000.0 / total) / 100.0 : 0);
        return stats;
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                }
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    yield String.valueOf((long) val);
                }
                yield String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

    private boolean isRowEmpty(Row row) {
        for (int c = 0; c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String val = getCellStringValue(cell);
                if (!val.isEmpty()) return false;
            }
        }
        return true;
    }

}
