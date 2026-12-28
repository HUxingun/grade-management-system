package com.example.gms.repository;

import com.example.gms.entity.CourseOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseOfferingRepository extends JpaRepository<CourseOffering, Long> {

    @Query("""
            select o from CourseOffering o
            where (:semester is null or o.semester = :semester)
              and (:teacherId is null or o.teacher.id = :teacherId)
              and (:clazzId is null or o.clazz.id = :clazzId)
            order by o.semester desc, o.course.code
            """)
    List<CourseOffering> search(@Param("semester") String semester,
                                @Param("teacherId") Long teacherId,
                                @Param("clazzId") Long clazzId);

    @Query("select distinct o.semester from CourseOffering o order by o.semester desc")
    List<String> findSemesters();

    boolean existsByClazzId(Long clazzId);

    boolean existsByCourseId(Long courseId);

    boolean existsByTeacherId(Long teacherId);

    long countByTeacherId(Long teacherId);
}
