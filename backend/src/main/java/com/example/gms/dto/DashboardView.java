package com.example.gms.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 首页统计看板数据。
 */
public record DashboardView(long studentCount, long teacherCount, long courseCount,
                            long offeringCount, long majorCount, long classCount,
                            BigDecimal averageScore, BigDecimal passRate, long gradeCount,
                            List<Map<String, Object>> majorAverages,
                            List<Map<String, Object>> semesterAverages,
                            List<Map<String, Object>> classRanking) {
}
