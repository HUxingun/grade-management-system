package com.example.gms.repository;

import com.example.gms.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findByOfferingId(Long offeringId);

    Optional<Grade> findByOfferingIdAndStudentId(Long offeringId, Long studentId);

    List<Grade> findByStudentId(Long studentId);

    boolean existsByStudentId(Long studentId);

    long countByOfferingId(Long offeringId);

    void deleteByOfferingId(Long offeringId);

    @Query("select avg(g.totalScore) from Grade g where g.totalScore is not null")
    Double averageTotalScore();

    @Query("select count(g) from Grade g where g.totalScore is not null")
    long countScored();

    @Query("select count(g) from Grade g where g.totalScore >= 60")
    long countPassed();

    @Query("""
            select m.name, avg(g.totalScore)
            from Grade g
            join g.student s
            join s.clazz c
            join c.major m
            where g.totalScore is not null
            group by m.name
            order by m.name
            """)
    List<Object[]> averageByMajor();

    @Query("""
            select o.semester, avg(g.totalScore)
            from Grade g
            join g.offering o
            where g.totalScore is not null
            group by o.semester
            order by o.semester
            """)
    List<Object[]> averageBySemester();

    @Query("""
            select c.name, avg(g.totalScore), count(g)
            from Grade g
            join g.student s
            join s.clazz c
            where g.totalScore is not null
            group by c.id, c.name
            order by avg(g.totalScore) desc
            """)
    List<Object[]> classRanking();

    @Query("""
            select count(g) from Grade g
            join g.student s
            where s.clazz.id = :clazzId and g.totalScore >= 60
            """)
    long countPassByClazz(@Param("clazzId") Long clazzId);
}
