package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.common.PageResult;
import com.example.gms.entity.Clazz;
import com.example.gms.entity.Student;
import com.example.gms.entity.User;
import com.example.gms.repository.ClazzRepository;
import com.example.gms.repository.GradeRepository;
import com.example.gms.repository.StudentRepository;
import com.example.gms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 学生管理，新增学生时自动创建登录账号。
 */
@Service
public class StudentService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final StudentRepository studentRepository;
    private final ClazzRepository clazzRepository;
    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          ClazzRepository clazzRepository,
                          UserRepository userRepository,
                          GradeRepository gradeRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.clazzRepository = clazzRepository;
        this.userRepository = userRepository;
        this.gradeRepository = gradeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<Student> page(String keyword, Long clazzId, int page, int size) {
        String kw = keyword == null ? "" : keyword.trim();
        Page<Student> result = studentRepository.search(kw, clazzId,
                PageRequest.of(Math.max(page - 1, 0), Math.min(Math.max(size, 1), 100)));
        return new PageResult<>(result.getContent(), result.getTotalElements(), page, size);
    }

    public List<Student> listByClazz(Long clazzId) {
        return studentRepository.findByClazzIdOrderByStudentNoAsc(clazzId);
    }

    @Transactional
    public Student create(Student payload) {
        if (payload.getStudentNo() == null || payload.getStudentNo().isBlank()) {
            throw new BusinessException(400, "学号不能为空");
        }
        String studentNo = payload.getStudentNo().trim();
        if (studentRepository.existsByStudentNo(studentNo)) {
            throw new BusinessException(400, "学号已存在");
        }
        if (userRepository.existsByUsername(studentNo)) {
            throw new BusinessException(400, "登录账号已存在");
        }
        payload.setId(null);
        payload.setStudentNo(studentNo);
        payload.setClazz(requireClazz(payload.getClazz()));

        User account = new User();
        account.setUsername(studentNo);
        account.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        account.setRole("STUDENT");
        account.setRealName(payload.getName());
        account.setStatus(1);
        account.setCreatedAt(LocalDateTime.now());
        account = userRepository.save(account);
        payload.setUserId(account.getId());
        return studentRepository.save(payload);
    }

    @Transactional
    public Student update(Long id, Student payload) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "学生不存在"));
        student.setName(payload.getName());
        student.setGender(payload.getGender());
        student.setBirthDate(payload.getBirthDate());
        student.setClazz(requireClazz(payload.getClazz()));
        student.setEnrollYear(payload.getEnrollYear());
        student.setPhone(payload.getPhone());
        student.setEmail(payload.getEmail());
        student.setStatus(payload.getStatus());
        return studentRepository.save(student);
    }

    @Transactional
    public void delete(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "学生不存在"));
        if (gradeRepository.existsByStudentId(id)) {
            throw new BusinessException(400, "该学生存在成绩记录，不能删除");
        }
        if (student.getUserId() != null) {
            userRepository.deleteById(student.getUserId());
        }
        studentRepository.deleteById(id);
    }

    private Clazz requireClazz(Clazz clazz) {
        if (clazz == null || clazz.getId() == null) {
            throw new BusinessException(400, "请选择所属班级");
        }
        return clazzRepository.findById(clazz.getId())
                .orElseThrow(() -> new BusinessException(400, "所属班级不存在"));
    }
}
