package com.college.attendance;

import java.io.FileOutputStream;
import java.sql.*;
import java.time.LocalDate;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelExport {

    public static void exportAttendance(
            Connection connection,
            LocalDate startDate,
            LocalDate endDate,
            String filePath) throws Exception {

        String sql = """
            SELECT
                s.usn,
                s.full_name,
                s.department,
                s.semester,
                SUM(CASE WHEN a.status = 'PRESENT'
                    THEN 1 ELSE 0 END) AS present_days,
                SUM(CASE WHEN a.status = 'ABSENT'
                    THEN 1 ELSE 0 END) AS absent_days,
                COUNT(a.id) AS total_classes
            FROM students s
            LEFT JOIN attendance a
                ON a.student_id = s.id
                AND a.attendance_date BETWEEN ? AND ?
            GROUP BY s.id, s.usn, s.full_name,
                     s.department, s.semester
            ORDER BY s.full_name
            """;

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Attendance Report");

            String[] headers = {
                "USN",
                "Student Name",
                "Department",
                "Semester",
                "Present",
                "Absent",
                "Total Classes",
                "Attendance Percentage"
            };

            Row header = sheet.createRow(0);

            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(style);
            }

            try (PreparedStatement ps =
                    connection.prepareStatement(sql)) {

                ps.setDate(1, Date.valueOf(startDate));
                ps.setDate(2, Date.valueOf(endDate));

                try (ResultSet rs = ps.executeQuery()) {

                    int rowNumber = 1;

                    while (rs.next()) {

                        Row row = sheet.createRow(rowNumber++);

                        int present = rs.getInt("present_days");
                        int absent = rs.getInt("absent_days");
                        int total = rs.getInt("total_classes");

                        double percentage = total == 0
                                ? 0
                                : (present * 100.0) / total;

                        row.createCell(0).setCellValue(rs.getString("usn"));
                        row.createCell(1).setCellValue(rs.getString("full_name"));
                        row.createCell(2).setCellValue(rs.getString("department"));
                        row.createCell(3).setCellValue(rs.getInt("semester"));
                        row.createCell(4).setCellValue(present);
                        row.createCell(5).setCellValue(absent);
                        row.createCell(6).setCellValue(total);
                        row.createCell(7).setCellValue(
                                String.format("%.2f%%", percentage));
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream output =
                    new FileOutputStream(filePath)) {

                workbook.write(output);
            }
        }
    }
}