package com.example.gms.repository;

import com.example.gms.entity.Clazz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClazzRepository extends JpaRepository<Clazz, Long> {

    List<Clazz> findAllByOrderByCodeAsc();

    List<Clazz> findByMajorIdOrderByCodeAsc(Long majorId);

    boolean existsByCode(String code);

    long countByMajorId(Long majorId);
}
