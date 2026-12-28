package com.example.gms.repository;

import com.example.gms.entity.Major;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MajorRepository extends JpaRepository<Major, Long> {

    List<Major> findAllByOrderByCodeAsc();

    boolean existsByCode(String code);
}
