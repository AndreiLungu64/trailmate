package com.trailmate.review.repository;

import com.trailmate.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByTrailId(Long trailId);

    List<Review> findByAuthor(String author);
}
