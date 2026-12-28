package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.dto.GradeInput;
import com.example.gms.dto.GradeRow;
import com.example.gms.dto.MyGradeView;
import com.example.gms.dto.TranscriptView;
import com.example.gms.entity.CourseOffering;
import com.example.gms.entity.Grade;
import com.example.gms.entity.Student;
import com.example.gms.repository.GradeRepository;
import com.example.gms.repository.StudentRepository;
import com.example.gms.security.LoginUser;
import com.example.gms.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 成绩录入、查询与学分绩点计算。
 */
@Service
public class GradeService {

    private static final BigDecimal USUAL_WEIGHT = new BigDecimal("0.3");
    private static final BigDecimal EXAM_WEIGHT = new BigDecimal("0.7");

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final OfferingService offeringService;

    public GradeService(GradeRepository gradeRepository,
                        StudentRepository studentRepository,
                        OfferingService offeringService) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.offeringService = offeringService;
    }

    /**
     * 教学班成绩录入列表，未录入的学生也会返回空行。
     */
    public List<GradeRow> roster(Long offeringId) {
        CourseOffering offering = offeringService.get(offeringId);
        checkReadAccess(offering);
        Map<Long, Grade> gradeMap = new HashMap<>();
        for (Grade grade : gradeRepository.findByOfferingId(offeringId)) {
            gradeMap.put(grade.getStudent().getId(), grade);
        }
        List<GradeRow> rows = new ArrayList<>();
        for (Student student : studentRepository.findByClazzIdOrderByStudentNoAsc(offering.getClazz().getId())) {
            Grade grade = gradeMap.get(student.getId());
            rows.add(new GradeRow(
                    grade == null ? null : grade.getId(),
                    student.getId(), student.getStudentNo(), student.getName(),
                    grade == null ? null : grade.getUsualScore(),
                    grade == null ? null : grade.getExamScore(),
                    grade == null ? null : grade.getTotalScore(),
                    grade == null ? null : grade.getGradePoint(),
                    grade == null ? null : grade.getStatus(),
                    grade == null ? null : grade.getRemark()));
        }
        return rows;
    }

    @Transactional
    public int save(Long offeringId, List<GradeInput> inputs) {
        CourseOffering offering = offeringService.get(offeringId);
        checkWriteAccess(offering);
        int saved = 0;
        for (GradeInput input : inputs) {
            if (input.getStudentId() == null) {
                continue;
            }
            Student student = studentRepository.findById(input.getStudentId())
                    .orElseThrow(() -> new BusinessException(400, "学生不存在"));
            if (!student.getClazz().getId().equals(offering.getClazz().getId())) {
                throw new BusinessException(400, "学生 " + student.getName() + " 不属于本教学班");
            }
            if (input.getUsualScore() == null && input.getExamScore() == null) {
                continue;
            }
            validateScore(input.getUsualScore(), "平时成绩");
            validateScore(input.getExamScore(), "考试成绩");

            Grade grade = gradeRepository.findByOfferingIdAndStudentId(offeringId, student.getId())
                    .orElseGet(() -> {
                        Grade created = new Grade();
                        created.setOffering(offering);
                        created.setStudent(student);
                        return created;
                    });
            grade.setUsualScore(input.getUsualScore());
            grade.setExamScore(input.getExamScore());
            BigDecimal total = calculateTotal(input.getUsualScore(), input.getExamScore());
            grade.setTotalScore(total);
            grade.setGradePoint(calculatePoint(total));
            grade.setStatus(input.getStatus() == null || input.getStatus().isBlank() ? "正常" : input.getStatus());
            grade.setRemark(input.getRemark());
            grade.setUpdatedAt(LocalDateTime.now());
            gradeRepository.save(grade);
            saved++;
        }
        return saved;
    }

    public TranscriptView transcript(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(404, "学生不存在"));
        LoginUser loginUser = UserContext.get();
        if ("STUDENT".equals(loginUser.role()) && !studentId.equals(loginUser.refId())) {
            throw new BusinessException(403, "只能查看本人成绩");
        }

        List<Grade> grades = gradeRepository.findByStudentId(studentId);
        grades.sort(Comparator.comparing((Grade g) -> g.getOffering().getSemester()).reversed()
                .thenComparing(g -> g.getOffering().getCourse().getCode()));

        List<MyGradeView> views = new ArrayList<>();
        BigDecimal weightedPoint = BigDecimal.ZERO;
        BigDecimal gpaCredit = BigDecimal.ZERO;
        BigDecimal earnedCredit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        int failed = 0;

        for (Grade grade : grades) {
            CourseOffering offering = grade.getOffering();
            BigDecimal credit = offering.getCourse().getCredit();
            views.add(new MyGradeView(grade.getId(),
                    offering.getCourse().getCode(),
                    offering.getCourse().getName(),
                    credit,
                    offering.getSemester(),
                    offering.getTeacher().getName(),
                    offering.getExamType(),
                    grade.getUsualScore(), grade.getExamScore(), grade.getTotalScore(),
                    grade.getGradePoint(), grade.getStatus()));
            if (grade.getTotalScore() == null) {
                continue;
            }
            totalCredit = totalCredit.add(credit);
            if (grade.getGradePoint() != null) {
                weightedPoint = weightedPoint.add(credit.multiply(grade.getGradePoint()));
                gpaCredit = gpaCredit.add(credit);
            }
            if (grade.getTotalScore().compareTo(new BigDecimal("60")) >= 0) {
                earnedCredit = earnedCredit.add(credit);
            } else {
                failed++;
            }
        }

        BigDecimal gpa = gpaCredit.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO.setScale(2)
                : weightedPoint.divide(gpaCredit, 2, RoundingMode.HALF_UP);
        return new TranscriptView(views, gpa, earnedCredit, totalCredit, views.size(), failed);
    }

    public TranscriptView myTranscript() {
        LoginUser loginUser = UserContext.get();
        if (!"STUDENT".equals(loginUser.role()) || loginUser.refId() == null) {
            throw new BusinessException(403, "当前账号不是学生账号");
        }
        return transcript(loginUser.refId());
    }

    private void checkReadAccess(CourseOffering offering) {
        LoginUser loginUser = UserContext.get();
        if ("ADMIN".equals(loginUser.role())) {
            return;
        }
        if ("TEACHER".equals(loginUser.role()) && loginUser.refId() != null
                && loginUser.refId().equals(offering.getTeacher().getId())) {
            return;
        }
        throw new BusinessException(403, "只能查看本人授课的教学班");
    }

    private void checkWriteAccess(CourseOffering offering) {
        LoginUser loginUser = UserContext.get();
        if ("ADMIN".equals(loginUser.role())) {
            return;
        }
        if ("TEACHER".equals(loginUser.role()) && loginUser.refId() != null
                && loginUser.refId().equals(offering.getTeacher().getId())) {
            return;
        }
        throw new BusinessException(403, "只能录入本人授课课程的成绩");
    }

    private void validateScore(BigDecimal score, String label) {
        if (score == null) {
            return;
        }
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException(400, label + "必须在 0 到 100 之间");
        }
    }

    private BigDecimal calculateTotal(BigDecimal usual, BigDecimal exam) {
        BigDecimal total;
        if (usual != null && exam != null) {
            total = usual.multiply(USUAL_WEIGHT).add(exam.multiply(EXAM_WEIGHT));
        } else if (usual != null) {
            total = usual;
        } else {
            total = exam;
        }
        return total.setScale(1, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePoint(BigDecimal total) {
        if (total == null) {
            return null;
        }
        if (total.compareTo(new BigDecimal("60")) < 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal point = total.subtract(new BigDecimal("50")).divide(new BigDecimal("10"), 2, RoundingMode.HALF_UP);
        return point.min(new BigDecimal("5.00"));
    }

    public Optional<Grade> findByOfferingAndStudent(Long offeringId, Long studentId) {
        return gradeRepository.findByOfferingIdAndStudentId(offeringId, studentId);
    }
}
