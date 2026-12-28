package com.example.gms.repository;

import com.example.gms.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findAllByOrderByCodeAsc();

    boolean existsByCode(String code);
}
