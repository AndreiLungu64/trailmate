package com.trailmate.trail.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "trails")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String region;

    @Column(nullable = false)
    private String difficulty;

    @Column(name = "length_km", nullable = false)
    private Double lengthKm;

    @Column(name = "estimated_duration", nullable = false)
    private String estimatedDuration;

    @Column(name = "best_season")
    private String bestSeason;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url")
    private String imageUrl;
}
