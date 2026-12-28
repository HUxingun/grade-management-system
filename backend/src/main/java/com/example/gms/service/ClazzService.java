package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.entity.Clazz;
import com.example.gms.entity.Major;
import com.example.gms.repository.ClazzRepository;
import com.example.gms.repository.CourseOfferingRepository;
import com.example.gms.repository.MajorRepository;
import com.example.gms.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 班级管理。
 */
@Service
public class ClazzService {

    private final ClazzRepository clazzRepository;
    private final MajorRepository majorRepository;
    private final StudentRepository studentRepository;
    private final CourseOfferingRepository offeringRepository;

    public ClazzService(ClazzRepository clazzRepository,
                        MajorRepository majorRepository,
                        StudentRepository studentRepository,
                        CourseOfferingRepository offeringRepository) {
        this.clazzRepository = clazzRepository;
        this.majorRepository = majorRepository;
        this.studentRepository = studentRepository;
        this.offeringRepository = offeringRepository;
    }

    public List<Clazz> list(Long majorId) {
        return majorId == null
                ? clazzRepository.findAllByOrderByCodeAsc()
                : clazzRepository.findByMajorIdOrderByCodeAsc(majorId);
    }

    @Transactional
    public Clazz create(Clazz payload) {
        if (payload.getCode() == null || payload.getCode().isBlank()) {
            throw new BusinessException(400, "班级编号不能为空");
        }
        if (clazzRepository.existsByCode(payload.getCode().trim())) {
            throw new BusinessException(400, "班级编号已存在");
        }
        payload.setId(null);
        payload.setCode(payload.getCode().trim());
        payload.setMajor(requireMajor(payload.getMajor()));
        return clazzRepository.save(payload);
    }

    @Transactional
    public Clazz update(Long id, Clazz payload) {
        Clazz clazz = clazzRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "班级不存在"));
        if (!clazz.getCode().equals(payload.getCode()) && clazzRepository.existsByCode(payload.getCode())) {
            throw new BusinessException(400, "班级编号已存在");
        }
        clazz.setCode(payload.getCode());
        clazz.setName(payload.getName());
        clazz.setMajor(requireMajor(payload.getMajor()));
        clazz.setGradeYear(payload.getGradeYear());
        clazz.setCounselor(payload.getCounselor());
        return clazzRepository.save(clazz);
    }

    @Transactional
    public void delete(Long id) {
        if (studentRepository.existsByClazzId(id)) {
            throw new BusinessException(400, "该班级下仍有学生，不能删除");
        }
        if (offeringRepository.existsByClazzId(id)) {
            throw new BusinessException(400, "该班级存在开课记录，不能删除");
        }
        clazzRepository.deleteById(id);
    }

    private Major requireMajor(Major major) {
        if (major == null || major.getId() == null) {
            throw new BusinessException(400, "请选择所属专业");
        }
        return majorRepository.findById(major.getId())
                .orElseThrow(() -> new BusinessException(400, "所属专业不存在"));
    }
}
