package com.example.gms.service;

import com.example.gms.dto.DashboardView;
import com.example.gms.dto.OfferingStats;
import com.example.gms.entity.CourseOffering;
import com.example.gms.entity.Grade;
import com.example.gms.repository.ClazzRepository;
import com.example.gms.repository.CourseOfferingRepository;
import com.example.gms.repository.CourseRepository;
import com.example.gms.repository.GradeRepository;
import com.example.gms.repository.MajorRepository;
import com.example.gms.repository.StudentRepository;
import com.example.gms.repository.TeacherRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 成绩统计分析。
 */
@Service
public class StatsService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final CourseOfferingRepository offeringRepository;
    private final MajorRepository majorRepository;
    private final ClazzRepository clazzRepository;
    private final GradeRepository gradeRepository;

    public StatsService(StudentRepository studentRepository,
                        TeacherRepository teacherRepository,
                        CourseRepository courseRepository,
                        CourseOfferingRepository offeringRepository,
                        MajorRepository majorRepository,
                        ClazzRepository clazzRepository,
                        GradeRepository gradeRepository) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.offeringRepository = offeringRepository;
        this.majorRepository = majorRepository;
        this.clazzRepository = clazzRepository;
        this.gradeRepository = gradeRepository;
    }

    public DashboardView dashboard() {
        long scored = gradeRepository.countScored();
        long passed = gradeRepository.countPassed();
        BigDecimal average = round(gradeRepository.averageTotalScore());
        BigDecimal passRate = scored == 0
                ? BigDecimal.ZERO.setScale(1)
                : BigDecimal.valueOf(passed * 100.0 / scored).setScale(1, RoundingMode.HALF_UP);

        return new DashboardView(
                studentRepository.count(),
                teacherRepository.count(),
                courseRepository.count(),
                offeringRepository.count(),
                majorRepository.count(),
                clazzRepository.count(),
                average, passRate, scored,
                toMapList(gradeRepository.averageByMajor(), "name", "value"),
                toMapList(gradeRepository.averageBySemester(), "name", "value"),
                toMapList(gradeRepository.classRanking(), "name", "value", "count"));
    }

    public OfferingStats offeringStats(Long offeringId) {
        CourseOffering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new com.example.gms.common.BusinessException(404, "教学班不存在"));
        List<Grade> grades = gradeRepository.findByOfferingId(offeringId);
        List<BigDecimal> scores = grades.stream()
                .map(Grade::getTotalScore)
                .filter(score -> score != null)
                .toList();

        List<Integer> distribution = new ArrayList<>(List.of(0, 0, 0, 0, 0));
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal max = null;
        BigDecimal min = null;
        int passed = 0;
        for (BigDecimal score : scores) {
            sum = sum.add(score);
            max = max == null ? score : max.max(score);
            min = min == null ? score : min.min(score);
            if (score.compareTo(new BigDecimal("60")) >= 0) {
                passed++;
            }
            int bin;
            if (score.compareTo(new BigDecimal("90")) >= 0) {
                bin = 0;
            } else if (score.compareTo(new BigDecimal("80")) >= 0) {
                bin = 1;
            } else if (score.compareTo(new BigDecimal("70")) >= 0) {
                bin = 2;
            } else if (score.compareTo(new BigDecimal("60")) >= 0) {
                bin = 3;
            } else {
                bin = 4;
            }
            distribution.set(bin, distribution.get(bin) + 1);
        }

        BigDecimal average = scores.isEmpty() ? BigDecimal.ZERO
                : sum.divide(BigDecimal.valueOf(scores.size()), 1, RoundingMode.HALF_UP);
        BigDecimal passRate = scores.isEmpty() ? BigDecimal.ZERO
                : BigDecimal.valueOf(passed * 100.0 / scores.size()).setScale(1, RoundingMode.HALF_UP);

        return new OfferingStats(offering.getId(),
                offering.getCourse().getName(),
                offering.getClazz().getName(),
                offering.getSemester(),
                offering.getTeacher().getName(),
                grades.size(), scores.size(),
                average, max, min, passRate, distribution);
    }

    private BigDecimal round(Double value) {
        return value == null ? BigDecimal.ZERO : BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
    }

    private List<Map<String, Object>> toMapList(List<Object[]> rows, String... keys) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            for (int i = 0; i < keys.length; i++) {
                Object value = i < row.length ? row[i] : null;
                if (value instanceof Double number) {
                    value = BigDecimal.valueOf(number).setScale(1, RoundingMode.HALF_UP);
                }
                item.put(keys[i], value);
            }
            result.add(item);
        }
        return result;
    }
}
