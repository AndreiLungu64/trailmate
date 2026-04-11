package com.trailmate.review.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewRequest {

    private Long trailId;
    private String author;
    private Integer rating;
    private String comment;
}
