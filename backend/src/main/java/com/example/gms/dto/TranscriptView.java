package com.example.gms.dto;

import java.math.BigDecimal;

/**
 * 学生成绩汇总，包含 GPA 与学分。
 */
public record TranscriptView(java.util.List<MyGradeView> grades,
                             BigDecimal gpa,
                             BigDecimal earnedCredit,
                             BigDecimal totalCredit,
                             int courseCount,
                             int failedCount) {
}
