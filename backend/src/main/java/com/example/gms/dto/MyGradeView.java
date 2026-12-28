package com.example.gms.dto;

import java.math.BigDecimal;

/**
 * 学生查看成绩时的一行数据。
 */
public record MyGradeView(Long gradeId, String courseCode, String courseName, BigDecimal credit,
                          String semester, String teacherName, String examType,
                          BigDecimal usualScore, BigDecimal examScore, BigDecimal totalScore,
                          BigDecimal gradePoint, String status) {
}
