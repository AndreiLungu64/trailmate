package com.trailmate.trail.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrailResponse {

    private Long id;
    private String name;
    private String region;
    private String difficulty;
    private Double lengthKm;
    private String estimatedDuration;
    private String bestSeason;
    private String description;
    private String imageUrl;
}
