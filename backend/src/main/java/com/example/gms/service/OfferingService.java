package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.entity.Clazz;
import com.example.gms.entity.Course;
import com.example.gms.entity.CourseOffering;
import com.example.gms.entity.Teacher;
import com.example.gms.repository.ClazzRepository;
import com.example.gms.repository.CourseOfferingRepository;
import com.example.gms.repository.CourseRepository;
import com.example.gms.repository.GradeRepository;
import com.example.gms.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 教学班（开课）管理。
 */
@Service
public class OfferingService {

    private final CourseOfferingRepository offeringRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final ClazzRepository clazzRepository;
    private final GradeRepository gradeRepository;

    public OfferingService(CourseOfferingRepository offeringRepository,
                           CourseRepository courseRepository,
                           TeacherRepository teacherRepository,
                           ClazzRepository clazzRepository,
                           GradeRepository gradeRepository) {
        this.offeringRepository = offeringRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.clazzRepository = clazzRepository;
        this.gradeRepository = gradeRepository;
    }

    public List<CourseOffering> search(String semester, Long teacherId, Long clazzId) {
        String value = (semester == null || semester.isBlank()) ? null : semester;
        return offeringRepository.search(value, teacherId, clazzId);
    }

    public List<String> semesters() {
        return offeringRepository.findSemesters();
    }

    public CourseOffering get(Long id) {
        return offeringRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "教学班不存在"));
    }

    @Transactional
    public CourseOffering create(CourseOffering payload) {
        payload.setId(null);
        payload.setCourse(requireCourse(payload.getCourse()));
        payload.setTeacher(requireTeacher(payload.getTeacher()));
        payload.setClazz(requireClazz(payload.getClazz()));
        if (payload.getSemester() == null || payload.getSemester().isBlank()) {
            throw new BusinessException(400, "请填写学期");
        }
        return offeringRepository.save(payload);
    }

    @Transactional
    public CourseOffering update(Long id, CourseOffering payload) {
        CourseOffering offering = get(id);
        offering.setCourse(requireCourse(payload.getCourse()));
        offering.setTeacher(requireTeacher(payload.getTeacher()));
        offering.setClazz(requireClazz(payload.getClazz()));
        offering.setSemester(payload.getSemester());
        offering.setExamType(payload.getExamType());
        offering.setClassroom(payload.getClassroom());
        return offeringRepository.save(offering);
    }

    @Transactional
    public void delete(Long id) {
        CourseOffering offering = get(id);
        long gradeCount = gradeRepository.countByOfferingId(id);
        if (gradeCount > 0) {
            gradeRepository.deleteByOfferingId(id);
        }
        offeringRepository.delete(offering);
    }

    private Course requireCourse(Course course) {
        if (course == null || course.getId() == null) {
            throw new BusinessException(400, "请选择课程");
        }
        return courseRepository.findById(course.getId())
                .orElseThrow(() -> new BusinessException(400, "课程不存在"));
    }

    private Teacher requireTeacher(Teacher teacher) {
        if (teacher == null || teacher.getId() == null) {
            throw new BusinessException(400, "请选择授课教师");
        }
        return teacherRepository.findById(teacher.getId())
                .orElseThrow(() -> new BusinessException(400, "教师不存在"));
    }

    private Clazz requireClazz(Clazz clazz) {
        if (clazz == null || clazz.getId() == null) {
            throw new BusinessException(400, "请选择上课班级");
        }
        return clazzRepository.findById(clazz.getId())
                .orElseThrow(() -> new BusinessException(400, "班级不存在"));
    }
}
