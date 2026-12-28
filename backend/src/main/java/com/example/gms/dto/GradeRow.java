package com.example.gms.dto;

import java.math.BigDecimal;

/**
 * 成绩录入页面的一行数据。
 */
public record GradeRow(Long gradeId, Long studentId, String studentNo, String studentName,
                       BigDecimal usualScore, BigDecimal examScore, BigDecimal totalScore,
                       BigDecimal gradePoint, String status, String remark) {
}
