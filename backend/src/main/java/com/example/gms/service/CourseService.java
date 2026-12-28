package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.entity.Course;
import com.example.gms.repository.CourseOfferingRepository;
import com.example.gms.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 课程管理。
 */
@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseOfferingRepository offeringRepository;

    public CourseService(CourseRepository courseRepository, CourseOfferingRepository offeringRepository) {
        this.courseRepository = courseRepository;
        this.offeringRepository = offeringRepository;
    }

    public List<Course> list() {
        return courseRepository.findAllByOrderByCodeAsc();
    }

    @Transactional
    public Course create(Course payload) {
        if (payload.getCode() == null || payload.getCode().isBlank()) {
            throw new BusinessException(400, "课程代码不能为空");
        }
        if (courseRepository.existsByCode(payload.getCode().trim())) {
            throw new BusinessException(400, "课程代码已存在");
        }
        if (payload.getCredit() == null || payload.getCredit().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(400, "学分必须大于 0");
        }
        payload.setId(null);
        payload.setCode(payload.getCode().trim());
        return courseRepository.save(payload);
    }

    @Transactional
    public Course update(Long id, Course payload) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "课程不存在"));
        if (!course.getCode().equals(payload.getCode()) && courseRepository.existsByCode(payload.getCode())) {
            throw new BusinessException(400, "课程代码已存在");
        }
        course.setCode(payload.getCode());
        course.setName(payload.getName());
        course.setCredit(payload.getCredit());
        course.setHours(payload.getHours());
        course.setType(payload.getType());
        course.setCollege(payload.getCollege());
        return courseRepository.save(course);
    }

    @Transactional
    public void delete(Long id) {
        if (offeringRepository.existsByCourseId(id)) {
            throw new BusinessException(400, "该课程存在开课记录，不能删除");
        }
        courseRepository.deleteById(id);
    }
}
