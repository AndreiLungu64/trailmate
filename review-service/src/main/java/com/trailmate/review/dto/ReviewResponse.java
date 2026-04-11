package com.trailmate.review.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {

    private Long id;
    private Long trailId;
    private String author;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
