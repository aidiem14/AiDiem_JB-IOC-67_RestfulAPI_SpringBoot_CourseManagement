package com.example.coursemanagement.repository;

import com.example.coursemanagement.model.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Integer> {
    Optional<LessonProgress> findByEnrollment_EnrollmentIdAndLesson_LessonId(Integer enrollmentId, Integer lessonId);
    long countByEnrollment_EnrollmentIdAndIsCompletedTrue(Integer enrollmentId);
}
