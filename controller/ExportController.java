package com.example.attendance.controller;

import com.example.attendance.entity.Attendance;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.service.CourseService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private CourseService courseService;

    @GetMapping("/attendance")
    public void exportAttendance(@RequestParam(required = false) String courseId,
                                  @RequestParam(required = false) String studentId,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) String startDate,
                                  @RequestParam(required = false) String endDate,
                                  HttpServletResponse response) throws IOException {

        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;
        if (startDate != null && !startDate.isEmpty()) {
            startDateTime = LocalDate.parse(startDate).atStartOfDay();
        }
        if (endDate != null && !endDate.isEmpty()) {
            endDateTime = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
        }

        Sort sort = Sort.by("checkInTime").descending();
        Page<Attendance> page = attendanceService.search(
                courseId, studentId, status, startDateTime, endDateTime,
                PageRequest.of(0, Integer.MAX_VALUE, sort));

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("考勤记录");

            // 标题行样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            String[] columns = {"学号", "姓名", "课程编号", "打卡时间", "座位", "状态", "备注", "IP"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            int rowNum = 1;
            for (Attendance a : page.getContent()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(a.getStudentId());
                row.createCell(1).setCellValue(a.getStudentName());
                row.createCell(2).setCellValue(a.getCourseId());
                row.createCell(3).setCellValue(a.getCheckInTime() != null ? a.getCheckInTime().format(fmt) : "");
                row.createCell(4).setCellValue(a.getSeatRow() != null ? a.getSeatRow() + "排" + a.getSeatCol() + "列" : "");
                row.createCell(5).setCellValue(statusToChinese(a.getStatus()));
                row.createCell(6).setCellValue(a.getRemark() != null ? a.getRemark() : "");
                row.createCell(7).setCellValue(a.getIp() != null ? a.getIp() : "");
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            String filename = "attendance_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8));

            workbook.write(response.getOutputStream());
            response.getOutputStream().flush();
        }
    }

    private String statusToChinese(String status) {
        if (status == null) return "";
        return switch (status) {
            case "NORMAL" -> "正常";
            case "LATE" -> "迟到";
            case "EARLY" -> "早退";
            case "ABSENT" -> "缺勤";
            default -> status;
        };
    }
}
