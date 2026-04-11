package com.trailmate.review.service;

import com.trailmate.review.dto.ReviewRequest;
import com.trailmate.review.dto.ReviewResponse;
import com.trailmate.review.entity.Review;
import com.trailmate.review.messaging.SqsMessageSender;
import com.trailmate.review.repository.ReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SqsMessageSender sqsMessageSender;

    public ReviewResponse createReview(ReviewRequest request) {
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        if (request.getAuthor() == null || request.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Author name is required");
        }
        if (request.getTrailId() == null) {
            throw new IllegalArgumentException("Trail ID is required");
        }

        Review review = toEntity(request);
        Review saved = reviewRepository.save(review);

        sqsMessageSender.sendReviewMessage(saved);

        return toResponse(saved);
    }

    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ReviewResponse getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + id));
        return toResponse(review);
    }

    public List<ReviewResponse> getReviewsByTrailId(Long trailId) {
        return reviewRepository.findByTrailId(trailId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public void deleteReview(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new RuntimeException("Review not found with id: " + id);
        }
        reviewRepository.deleteById(id);
    }

    private ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .trailId(review.getTrailId())
                .author(review.getAuthor())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }

    private Review toEntity(ReviewRequest request) {
        return Review.builder()
                .trailId(request.getTrailId())
                .author(request.getAuthor())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
    }
}
