package com.example.gms.repository;

import com.example.gms.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("""
            select s from Student s
            where (:keyword = '' or s.name like concat('%', :keyword, '%')
                   or s.studentNo like concat('%', :keyword, '%'))
              and (:clazzId is null or s.clazz.id = :clazzId)
            order by s.studentNo
            """)
    Page<Student> search(@Param("keyword") String keyword,
                         @Param("clazzId") Long clazzId,
                         Pageable pageable);

    List<Student> findByClazzIdOrderByStudentNoAsc(Long clazzId);

    Optional<Student> findByStudentNo(String studentNo);

    Optional<Student> findByUserId(Long userId);

    boolean existsByStudentNo(String studentNo);

    boolean existsByClazzId(Long clazzId);

    long countByClazzId(Long clazzId);
}
