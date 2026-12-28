package com.example.gms.service;

import com.example.gms.common.BusinessException;
import com.example.gms.dto.ChangePasswordRequest;
import com.example.gms.dto.LoginRequest;
import com.example.gms.dto.LoginResponse;
import com.example.gms.entity.Student;
import com.example.gms.entity.Teacher;
import com.example.gms.entity.User;
import com.example.gms.repository.StudentRepository;
import com.example.gms.repository.TeacherRepository;
import com.example.gms.repository.UserRepository;
import com.example.gms.security.JwtUtil;
import com.example.gms.security.LoginUser;
import com.example.gms.security.UserContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录、当前用户信息与密码修改。
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       StudentRepository studentRepository,
                       TeacherRepository teacherRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new BusinessException(400, "用户名或密码错误"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被停用，请联系管理员");
        }
        Long refId = resolveRefId(user);
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(),
                user.getRealName(), user.getRole(), refId);
        return new LoginResponse(jwtUtil.generate(loginUser), user.getId(), user.getUsername(),
                user.getRealName(), user.getRole(), refId);
    }

    public LoginUser current() {
        return UserContext.get();
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        LoginUser loginUser = UserContext.get();
        User user = userRepository.findById(loginUser.userId())
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "原密码不正确");
        }
        if (request.getNewPassword().length() < 6) {
            throw new BusinessException(400, "新密码长度不能少于 6 位");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private Long resolveRefId(User user) {
        if ("STUDENT".equals(user.getRole())) {
            return studentRepository.findByUserId(user.getId()).map(Student::getId).orElse(null);
        }
        if ("TEACHER".equals(user.getRole())) {
            return teacherRepository.findByUserId(user.getId()).map(Teacher::getId).orElse(null);
        }
        return null;
    }
}
