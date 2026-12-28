package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.entity.Major;
import com.example.gms.repository.ClazzRepository;
import com.example.gms.repository.MajorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 专业管理。
 */
@Service
public class MajorService {

    private final MajorRepository majorRepository;
    private final ClazzRepository clazzRepository;

    public MajorService(MajorRepository majorRepository, ClazzRepository clazzRepository) {
        this.majorRepository = majorRepository;
        this.clazzRepository = clazzRepository;
    }

    public List<Major> list() {
        return majorRepository.findAllByOrderByCodeAsc();
    }

    @Transactional
    public Major create(Major major) {
        major.setId(null);
        if (major.getCode() == null || major.getCode().isBlank()) {
            throw new BusinessException(400, "专业代码不能为空");
        }
        if (majorRepository.existsByCode(major.getCode().trim())) {
            throw new BusinessException(400, "专业代码已存在");
        }
        major.setCode(major.getCode().trim());
        if (major.getDuration() == null) {
            major.setDuration(4);
        }
        return majorRepository.save(major);
    }

    @Transactional
    public Major update(Long id, Major payload) {
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "专业不存在"));
        if (!major.getCode().equals(payload.getCode()) && majorRepository.existsByCode(payload.getCode())) {
            throw new BusinessException(400, "专业代码已存在");
        }
        major.setCode(payload.getCode());
        major.setName(payload.getName());
        major.setCollege(payload.getCollege());
        major.setDuration(payload.getDuration());
        major.setDegree(payload.getDegree());
        return majorRepository.save(major);
    }

    @Transactional
    public void delete(Long id) {
        if (clazzRepository.countByMajorId(id) > 0) {
            throw new BusinessException(400, "该专业下仍有班级，不能删除");
        }
        majorRepository.deleteById(id);
    }
}
