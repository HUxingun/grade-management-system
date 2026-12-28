package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.entity.Student;
import com.example.gms.entity.Teacher;
import com.example.gms.entity.User;
import com.example.gms.repository.CourseOfferingRepository;
import com.example.gms.repository.GradeRepository;
import com.example.gms.repository.StudentRepository;
import com.example.gms.repository.TeacherRepository;
import com.example.gms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 教师管理，新增教师时自动创建登录账号。
 */
@Service
public class TeacherService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final CourseOfferingRepository offeringRepository;
    private final PasswordEncoder passwordEncoder;

    public TeacherService(TeacherRepository teacherRepository,
                          UserRepository userRepository,
                          CourseOfferingRepository offeringRepository,
                          PasswordEncoder passwordEncoder) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.offeringRepository = offeringRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Teacher> list() {
        return teacherRepository.findAllByOrderByTeacherNoAsc();
    }

    @Transactional
    public Teacher create(Teacher payload) {
        if (payload.getTeacherNo() == null || payload.getTeacherNo().isBlank()) {
            throw new BusinessException(400, "工号不能为空");
        }
        String teacherNo = payload.getTeacherNo().trim();
        if (teacherRepository.existsByTeacherNo(teacherNo)) {
            throw new BusinessException(400, "工号已存在");
        }
        if (userRepository.existsByUsername(teacherNo)) {
            throw new BusinessException(400, "登录账号已存在");
        }
        payload.setId(null);
        payload.setTeacherNo(teacherNo);

        User account = new User();
        account.setUsername(teacherNo);
        account.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        account.setRole("TEACHER");
        account.setRealName(payload.getName());
        account.setStatus(1);
        account.setCreatedAt(LocalDateTime.now());
        account = userRepository.save(account);
        payload.setUserId(account.getId());
        return teacherRepository.save(payload);
    }

    @Transactional
    public Teacher update(Long id, Teacher payload) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "教师不存在"));
        teacher.setName(payload.getName());
        teacher.setTitle(payload.getTitle());
        teacher.setCollege(payload.getCollege());
        teacher.setPhone(payload.getPhone());
        teacher.setEmail(payload.getEmail());
        return teacherRepository.save(teacher);
    }

    @Transactional
    public void delete(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "教师不存在"));
        if (offeringRepository.existsByTeacherId(id)) {
            throw new BusinessException(400, "该教师存在开课记录，不能删除");
        }
        if (teacher.getUserId() != null) {
            userRepository.deleteById(teacher.getUserId());
        }
        teacherRepository.deleteById(id);
    }
}
