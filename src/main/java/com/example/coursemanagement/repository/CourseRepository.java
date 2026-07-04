package com.example.coursemanagement.repository;

import com.example.coursemanagement.model.entity.Course;
import com.example.coursemanagement.model.entity.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {
    Page<Course> findByStatus(CourseStatus status, Pageable pageable);
    Page<Course> findByTeacher_UserId(Integer teacherId, Pageable pageable);

    @Query("select c from Course c where lower(c.title) like lower(concat('%', :keyword, '%')) or lower(c.description) like lower(concat('%', :keyword, '%'))")
    Page<Course> searchCourses(@Param("keyword") String keyword, Pageable pageable);
}
