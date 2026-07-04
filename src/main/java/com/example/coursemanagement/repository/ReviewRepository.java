package com.example.coursemanagement.repository;

import com.example.coursemanagement.model.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
    Page<Review> findByCourse_CourseId(Integer courseId, Pageable pageable);
    boolean existsByCourse_CourseIdAndStudent_UserId(Integer courseId, Integer studentId);
}
