package com.example.gms.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 单个教学班的成绩统计。
 */
public record OfferingStats(Long offeringId, String courseName, String className, String semester,
                            String teacherName, int studentCount, int scoredCount,
                            BigDecimal average, BigDecimal max, BigDecimal min,
                            BigDecimal passRate, List<Integer> distribution) {
}
