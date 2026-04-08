package com.trailmate.trail.service;

import com.trailmate.trail.dto.TrailRequest;
import com.trailmate.trail.dto.TrailResponse;
import com.trailmate.trail.entity.Trail;
import com.trailmate.trail.repository.TrailRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TrailService {

    private final TrailRepository trailRepository;

    public List<TrailResponse> getAllTrails() {
        return trailRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public TrailResponse getTrailById(Long id) {
        Trail trail = trailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trail not found with id: " + id));
        return toResponse(trail);
    }

    public TrailResponse createTrail(TrailRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Trail name is required");
        }
        if (request.getLengthKm() != null && request.getLengthKm() < 0) {
            throw new IllegalArgumentException("Trail length cannot be negative");
        }
        Trail trail = toEntity(request);
        Trail saved = trailRepository.save(trail);
        return toResponse(saved);
    }

    public TrailResponse updateTrail(Long id, TrailRequest request) {
        Trail trail = trailRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trail not found with id: " + id));

        trail.setName(request.getName());
        trail.setRegion(request.getRegion());
        trail.setDifficulty(request.getDifficulty());
        trail.setLengthKm(request.getLengthKm());
        trail.setEstimatedDuration(request.getEstimatedDuration());
        trail.setBestSeason(request.getBestSeason());
        trail.setDescription(request.getDescription());
        trail.setImageUrl(request.getImageUrl());

        Trail saved = trailRepository.save(trail);
        return toResponse(saved);
    }

    public void deleteTrail(Long id) {
        if (!trailRepository.existsById(id)) {
            throw new RuntimeException("Trail not found with id: " + id);
        }
        trailRepository.deleteById(id);
    }

    public List<TrailResponse> getTrailsByRegion(String region) {
        return trailRepository.findByRegion(region).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TrailResponse> getTrailsByDifficulty(String difficulty) {
        return trailRepository.findByDifficulty(difficulty).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TrailResponse> searchTrails(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllTrails();
        }
        return trailRepository.findByNameContainingIgnoreCase(keyword).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<TrailResponse> getTrailsByMaxLength(Double maxLength) {
        return trailRepository.findByLengthKmLessThanEqual(maxLength).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private TrailResponse toResponse(Trail trail) {
        return TrailResponse.builder()
                .id(trail.getId())
                .name(trail.getName())
                .region(trail.getRegion())
                .difficulty(trail.getDifficulty())
                .lengthKm(trail.getLengthKm())
                .estimatedDuration(trail.getEstimatedDuration())
                .bestSeason(trail.getBestSeason())
                .description(trail.getDescription())
                .imageUrl(trail.getImageUrl())
                .build();
    }

    private Trail toEntity(TrailRequest request) {
        return Trail.builder()
                .name(request.getName())
                .region(request.getRegion())
                .difficulty(request.getDifficulty())
                .lengthKm(request.getLengthKm())
                .estimatedDuration(request.getEstimatedDuration())
                .bestSeason(request.getBestSeason())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .build();
    }
}
