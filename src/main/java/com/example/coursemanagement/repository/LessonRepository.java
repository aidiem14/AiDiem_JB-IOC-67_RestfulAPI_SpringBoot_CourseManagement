package com.example.coursemanagement.repository;

import com.example.coursemanagement.model.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Integer> {
    List<Lesson> findByCourse_CourseIdOrderByOrderIndexAsc(Integer courseId);
    List<Lesson> findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(Integer courseId);
}
